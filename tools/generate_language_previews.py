#!/usr/bin/env python3
"""Build offline machine-translation previews from public app text.

These files are drafts, not reviewed translations. Run only with public text;
the generated files must be reviewed by speakers before release.
"""
import argparse
import concurrent.futures
import json
import pathlib
import re
import time
import urllib.parse
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parents[1]
DEST = ROOT / 'app/src/main/assets/translations'


def repair_known_odia_fragments(value):
    """Repair recurring character-level artifacts; the result still needs review."""
    value = (value.replace('ଅନ of ପଚାରିକ', 'ଅନୌପଚାରିକ')
             .replace('Histor ତିହାସିକ', 'ଐତିହାସିକ')
             .replace('ମ basic ଳିକ', 'ମୌଳିକ')
             .replace('medicines ଷଧ', 'ଔଷଧ'))
    value = re.sub(r'କ\s+(?:government|account|log|official|match|No|support)\s+ଣସି', 'କୌଣସି', value)
    return re.sub(r'ପ\s+Read\s+଼?', 'ପଢ଼', value)


def translate(language, source):
    url = 'https://translate.googleapis.com/translate_a/single?' + urllib.parse.urlencode({
        'client': 'gtx', 'sl': 'en', 'tl': language, 'dt': 't', 'q': '\n'.join(source)
    })
    error = None
    for attempt in range(3):
        try:
            request = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'})
            with urllib.request.urlopen(request, timeout=25) as response:
                data = json.load(response)
            lines = ''.join(part[0] for part in data[0] if part[0] is not None).split('\n')
            if len(lines) != len(source) or any(not x.strip() for x in lines):
                raise ValueError(f'Expected {len(source)} nonempty lines, got {len(lines)}')
            return lines
        except Exception as exc:
            error = exc
            time.sleep(1 + 2 * attempt)
    raise RuntimeError(f'{language}: {error}')


def build(language, keys):
    result = {}
    for i in range(0, len(keys), 20):
        batch = keys[i:i + 20]
        result.update(zip(batch, translate(language, batch)))
    if language == 'or':
        result = {key: repair_known_odia_fragments(value) for key, value in result.items()}
    # A category suffix needs its leading separator preserved.
    result[' services'] = ' ' + result['services'].strip()
    result['U N O F F I C I A L   D I R E C T O R Y'] = result['Unofficial directory']
    path = DEST / f'{language}.json'
    payload = {'language': language, 'status': 'machine-translated-preview',
               'source': 'Google Translate, generated from public catalogue and UI text',
               'translations': result}
    path.write_text(json.dumps(payload, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    return language, len(result)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('languages', nargs='+')
    args = parser.parse_args()
    template = json.loads((DEST / 'ta.json').read_text(encoding='utf-8'))['translations']
    keys = sorted((set(template) - {' services', 'U N O F F I C I A L   D I R E C T O R Y'}) |
                  {'services', 'Unofficial directory', 'Machine translation; awaiting review.'})
    with concurrent.futures.ThreadPoolExecutor(max_workers=5) as executor:
        futures = {executor.submit(build, language, keys): language for language in args.languages}
        failed = []
        for future in concurrent.futures.as_completed(futures):
            language = futures[future]
            try:
                print(*future.result(), flush=True)
            except Exception as exc:
                failed.append(language)
                print('FAILED', language, exc, flush=True)
    if failed:
        raise SystemExit('Failed languages: ' + ', '.join(failed))


if __name__ == '__main__':
    main()
