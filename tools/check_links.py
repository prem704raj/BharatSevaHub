#!/usr/bin/env python3
"""Conservative official-link checker for BharatSeva Hub.

A single HTTP error is never proof a government service has closed.
403/429/5xx/timeout: needs_manual_check, preserve existing publication status.
404/410: mark previously-live entry unverified (hide pending human review);
           preserve its last_verified date. Do not alter historical merged entries.
200: record reachability, without claiming human verification. Redirects from
specific pages to a home page, or to a different host, require manual review.

Only Python standard library is required. This script performs no user tracking.
"""
from __future__ import annotations

import argparse
import concurrent.futures
import datetime as dt
import json
import os
import pathlib
import re
import socket
import sys
import tempfile
import time
import urllib.error
import urllib.parse
import urllib.request
from collections import Counter
from dataclasses import dataclass
from typing import Any

USER_AGENT = 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36 BharatSevaLinkChecker/1.0'
DEFAULT_TIMEOUT = 12.0
MAX_RESPONSE_BYTES = 2_000_000
RETRY_HTTP = {408, 425, 429, 500, 502, 503, 504}

@dataclass
class Check:
    id: str
    result: str
    http_code: int | None
    message: str
    final_url: str | None = None


def safe_redirect(original: str, final: str, kind: str) -> bool:
    first, last = urllib.parse.urlparse(original), urllib.parse.urlparse(final)
    if last.scheme != 'https' or not last.hostname or last.username or last.password:
        return False
    if kind == 'app':
        return last.hostname == 'play.google.com' and last.path.startswith('/store/apps/details')
    if last.hostname == first.hostname:
        return True
    for suffix in ('.gov.in', '.nic.in', '.ac.in'):
        if first.hostname and first.hostname.endswith(suffix) and last.hostname.endswith(suffix):
            return True
    return False


def redirect_needs_review(original: str, final: str) -> bool:
    """Flag plausible but potentially misleading redirects without declaring a site dead."""
    first, last = urllib.parse.urlparse(original), urllib.parse.urlparse(final)
    first_host = (first.hostname or '').removeprefix('www.')
    last_host = (last.hostname or '').removeprefix('www.')
    if first_host != last_host:
        return True
    originally_specific = first.path not in ('', '/') or bool(first.query or first.fragment)
    ends_at_home = last.path in ('', '/') and not last.query and not last.fragment
    return originally_specific and ends_at_home


def fetch(url: str, timeout: float = DEFAULT_TIMEOUT):
    req = urllib.request.Request(url, method='GET', headers={
        'User-Agent': USER_AGENT, 'Accept': 'text/html,application/xhtml+xml,*/*;q=0.8',
        'Accept-Language': 'en-IN,en;q=0.9', 'Cache-Control': 'no-cache'
    })
    with urllib.request.urlopen(req, timeout=timeout) as response:
        code = response.status
        final_url = response.geturl()
        # Play listing metadata can appear after 1 MB of inline page data.
        # Keep the read bounded, and treat listings beyond this limit as manual review.
        body = response.read(MAX_RESPONSE_BYTES).decode('utf-8', errors='replace')
        return code, final_url, body


def check_entry(entry: dict, timeout: float = DEFAULT_TIMEOUT, retries: int = 2,
                get=fetch, pause=time.sleep) -> Check:
    entry_id = entry['id']
    if entry['status'] in ('merged', 'dead'):
        return Check(entry_id, 'skipped', None, 'Historical entry: retained for replacement notice')
    url = entry['url']
    last_error = None
    for attempt in range(retries + 1):
        try:
            code, final_url, body = get(url, timeout)
            if not safe_redirect(url, final_url, entry['type']):
                return Check(entry_id, 'needs_manual_check', code, 'Redirected to a different/untrusted host', final_url)
            if code in (404, 410):
                return Check(entry_id, 'unverified', code, 'Destination returned HTTP not found/gone', final_url)
            if code == 403 or code in RETRY_HTTP:
                last_error = Check(entry_id, 'needs_manual_check', code, f'HTTP {code}: may be bot protection or temporary outage', final_url)
                if attempt < retries and code in RETRY_HTTP: pause(min(2 ** attempt, 3))
                else: break
                continue
            if code < 200 or code >= 400:
                return Check(entry_id, 'needs_manual_check', code, f'Unexpected HTTP {code}', final_url)
            if entry['type'] == 'app':
                pkg = entry.get('package_id')
                query = urllib.parse.parse_qs(urllib.parse.urlparse(final_url).query)
                if not pkg or pkg not in query.get('id', []):
                    return Check(entry_id, 'needs_manual_check', code, 'Play Store package ID did not survive redirect', final_url)
                # A 200 from Play may be a region/consent screen: do not certify it as installed.
                if 'requested URL was not found' in body.lower() or 'item not found' in body.lower():
                    return Check(entry_id, 'unverified', code, 'Play Store indicates missing listing', final_url)
                if pkg not in body:
                    return Check(entry_id, 'needs_manual_check', code, 'Play HTML did not expose package ID; browser review needed', final_url)
            elif redirect_needs_review(url, final_url):
                return Check(entry_id, 'needs_manual_check', code,
                             'Destination redirected to another host or a home page; verify the intended service', final_url)
            return Check(entry_id, 'ok', code, 'HTTP reachable; end-to-end transaction not tested', final_url)
        except urllib.error.HTTPError as exc:
            code = exc.code
            if code in (404, 410):
                return Check(entry_id, 'unverified', code, f'HTTP {code}; human review required', url)
            last_error = Check(entry_id, 'needs_manual_check', code, f'HTTP {code}; may be anti-bot/temporary', url)
            if code not in RETRY_HTTP or attempt == retries: break
        except (TimeoutError, socket.timeout, urllib.error.URLError, ConnectionError, OSError) as exc:
            last_error = Check(entry_id, 'needs_manual_check', None, f'{type(exc).__name__}: {str(exc)[:140]}', url)
        if attempt < retries: pause(min(2 ** attempt, 3))
    return last_error or Check(entry_id, 'needs_manual_check', None, 'Unknown network failure', url)


def update_catalog(document: dict, results: list[Check], today: str):
    lookup = {x.id: x for x in results}
    for entry in document['entries']:
        check = lookup.get(entry['id'])
        if not check: continue
        if check.result == 'skipped': continue
        entry['check_status'] = check.result
        entry['last_checked'] = today
        entry['check_note'] = check.message
        if check.http_code is not None: entry['http_status'] = check.http_code
        if check.result == 'unverified' and entry['status'] == 'live':
            entry['status'] = 'unverified'
        # last_verified is reserved for a human source/publisher review. A reachable
        # HTTP response alone does not verify ownership or the service contents.
    live = Counter((e['type'], e['status']) for e in document['entries'])
    document['stats']['apps_live'] = live['app', 'live']
    document['stats']['sites_live'] = live['site', 'live']
    document['stats']['apps_merged'] = live['app', 'merged']
    document['stats']['sites_merged'] = live['site', 'merged']


def markdown_report(document: dict, results: list[Check], date: str) -> str:
    flagged = [x for x in results if x.result in ('unverified', 'needs_manual_check')]
    by_id = {x['id']: x for x in document['entries']}
    lines = [f'# BharatSeva Hub link review — {date}', '',
             f'Checked: **{len(results)}** · Needs review: **{len(flagged)}**', '',
             'Automated checks are not proof of service uptime. 403, timeouts and bot blocks are not treated as dead.', '']
    for x in flagged:
        e = by_id[x.id]
        lines += [f'- **{e["name"]}** (`{x.id}`): `{x.result}` · HTTP `{x.http_code or "n/a"}` · {x.message}',
                  f'  - URL: {e["url"]}', f'  - Verification source: {e["source_url"]}']
        if x.final_url and x.final_url != e['url']:
            lines.append(f'  - Final URL: {x.final_url}')
    if not flagged: lines.append('No failures in this run.')
    lines += ['', 'Review each item manually before labeling it permanently dead or editing official URLs.', '']
    return '\n'.join(lines)


def atomic_write(path: pathlib.Path, text: str):
    with tempfile.NamedTemporaryFile('w', encoding='utf-8', dir=path.parent, delete=False) as temp:
        temp.write(text); name = temp.name
    os.replace(name, path)


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--catalog', type=pathlib.Path, default=pathlib.Path('catalog.json'))
    parser.add_argument('--report', type=pathlib.Path, default=pathlib.Path('tools/link_report.json'))
    parser.add_argument('--markdown', type=pathlib.Path, default=pathlib.Path('tools/link_report.md'))
    parser.add_argument('--timeout', type=float, default=DEFAULT_TIMEOUT)
    parser.add_argument('--retries', type=int, default=2)
    parser.add_argument('--workers', type=int, default=4)
    parser.add_argument('--max-items', type=int, default=0)
    parser.add_argument('--dry-run', action='store_true')
    parser.add_argument('--only', help='Comma-separated entry IDs for a focused check')
    args = parser.parse_args(argv)
    document = json.loads(args.catalog.read_text(encoding='utf-8'))
    selected = [x for x in document['entries'] if not args.only or x['id'] in args.only.split(',')]
    if args.max_items: selected = selected[:args.max_items]
    today = dt.datetime.now(dt.timezone.utc).date().isoformat()
    with concurrent.futures.ThreadPoolExecutor(max_workers=max(1, min(args.workers, 8))) as pool:
        results = list(pool.map(lambda e: check_entry(e, args.timeout, args.retries), selected))
    update_catalog(document, results, today)
    counters = dict(Counter(r.result for r in results))
    report = {'checked_at': today, 'summary': counters, 'findings': [r.__dict__ for r in results]}
    if not args.dry_run:
        atomic_write(args.catalog, json.dumps(document, ensure_ascii=False, indent=2) + '\n')
    args.report.parent.mkdir(parents=True, exist_ok=True)
    atomic_write(args.report, json.dumps(report, ensure_ascii=False, indent=2) + '\n')
    atomic_write(args.markdown, markdown_report(document, results, today))
    print('Link check:', counters, 'dry-run' if args.dry_run else 'updated catalog')
    return 0


if __name__ == '__main__':
    sys.exit(main())
