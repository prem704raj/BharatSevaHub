#!/usr/bin/env python3
"""Validate source provenance, active-list safety and package IDs without network."""
import argparse
import datetime
import json
import pathlib
import re
from collections import Counter
from urllib.parse import parse_qs, urlparse

REQUIRED = {'id','name','type','category','state','official_owner','package_id','url',
            'languages','why_helpful','status','replaced_by','last_verified','source_url'}
CATEGORIES = {'travel','documents','jobs','exams','health','farming','money',
              'state_services','results','welfare','education'}
JURISDICTIONS = {'central', 'Andaman and Nicobar Islands', 'Andhra Pradesh', 'Arunachal Pradesh', 'Assam',
                 'Bihar', 'Chandigarh', 'Chhattisgarh', 'Dadra and Nagar Haveli and Daman and Diu', 'Delhi',
                 'Goa', 'Gujarat', 'Haryana', 'Himachal Pradesh', 'Jammu and Kashmir', 'Jharkhand', 'Karnataka',
                 'Kerala', 'Ladakh', 'Lakshadweep', 'Madhya Pradesh', 'Maharashtra', 'Manipur', 'Meghalaya',
                 'Mizoram', 'Nagaland', 'Odisha', 'Puducherry', 'Punjab', 'Rajasthan', 'Sikkim', 'Tamil Nadu',
                 'Telangana', 'Tripura', 'Uttar Pradesh', 'Uttarakhand', 'West Bengal'}


def validate(doc: dict, approved_hosts: set[str]):
    errors=[]
    if not isinstance(doc, dict): return ['Catalogue must be an object'], Counter(), 0
    items=doc.get('entries',[])
    if not isinstance(items, list): return ['Entries must be an array'], Counter(), 0
    if not 1 <= len(items) <= 2000: errors.append('Invalid catalogue size')
    if not any(isinstance(e,dict) and e.get('status') == 'live' for e in items): errors.append('Catalogue must contain at least one live service')
    raw_ids=[x.get('id') for x in items if isinstance(x,dict) and isinstance(x.get('id'),str)]
    ids=set(raw_ids)
    if len(ids) != len(raw_ids): errors.append('Duplicate IDs')
    if doc.get('schema_version') != 1: errors.append('Unsupported schema')
    valid_records=[]
    for index,e in enumerate(items):
        if not isinstance(e,dict):
            errors.append(f'Entry {index}: expected object');continue
        missing=REQUIRED-set(e)
        if missing: errors.append(f"{e.get('id')}: missing {sorted(missing)}");continue
        strings=('id','name','type','category','state','official_owner','url','status','last_verified','source_url')
        invalid=[field for field in strings if not isinstance(e[field],str)]
        invalid += [field for field in ('package_id','replaced_by') if e[field] is not None and not isinstance(e[field],str)]
        if invalid:
            errors.append(f"Entry {index}: invalid field types {sorted(invalid)}");continue
        valid_records.append(e)
        id=e['id']
        if not re.fullmatch(r'[a-z0-9][a-z0-9-]{0,79}',id):errors.append(f'{id}: malformed ID')
        if e['status'] not in ('live','merged','unverified','dead'):errors.append(f'{id}: unknown status')
        if e['type'] not in ('app','site'):errors.append(f'{id}: unknown type')
        if e['type']=='site' and e['package_id'] is not None:errors.append(f'{id}: website cannot have an app package')
        if e['category'] not in CATEGORIES:errors.append(f'{id}: unknown category')
        if e['state'] not in JURISDICTIONS:errors.append(f'{id}: unknown government')
        for field in ('name','official_owner','source_url'):
            if not isinstance(e[field],str) or not e[field].strip():errors.append(f'{id}: empty {field}')
        if any(isinstance(e[field],str) and len(e[field]) > limit for field,limit in (('name',160),('official_owner',200))):errors.append(f'{id}: owner/name too long')
        if not isinstance(e['languages'],list) or len(e['languages']) > 50 or any(not isinstance(x,str) or len(x) > 35 for x in e['languages']):errors.append(f'{id}: invalid languages')
        if not isinstance(e['why_helpful'],dict) or not all(e['why_helpful'].get(k) for k in ('en','hi')):
            errors.append(f'{id}: missing bilingual note')
        elif any(not isinstance(e['why_helpful'][k],str) or not e['why_helpful'][k].strip() or len(e['why_helpful'][k]) > 500 for k in ('en','hi')):
            errors.append(f'{id}: invalid bilingual note')
        try:datetime.date.fromisoformat(e['last_verified'])
        except ValueError:errors.append(f'{id}: invalid last_verified')
        if e['replaced_by'] is not None and (e['replaced_by'] not in ids or e['replaced_by'] == id):errors.append(f'{id}: invalid replacement')
        def check_url(url,kind):
            try:
                p=urlparse(url);host=p.hostname or '';port=p.port
            except ValueError: return False
            if len(url) > 2048 or p.scheme!='https' or not host or p.username or p.password or port not in (None,443):
                return False
            if kind=='app':return host=='play.google.com' and p.path=='/store/apps/details' and parse_qs(p.query).get('id')==[e['package_id']]
            return host in approved_hosts or host in ('gov.in','nic.in','ac.in') or host.endswith(('.gov.in','.nic.in','.ac.in'))
        if not check_url(e['url'],e['type']):errors.append(f'{id}: untrusted URL')
        try: source_kind='app' if urlparse(e['source_url']).hostname=='play.google.com' else 'site'
        except ValueError: source_kind='site'
        if not check_url(e['source_url'],source_kind):errors.append(f'{id}: untrusted source URL')
        if e['type']=='app' and not re.fullmatch(r'[A-Za-z]\w*(?:\.[A-Za-z]\w*)+',e['package_id'] or ''):
            errors.append(f'{id}: invalid package ID')
    # There must be no unverified or historical items in active UI query.
    active=[x for x in valid_records if x['status']=='live']
    return errors, Counter((e['type'],e['status']) for e in valid_records),len(active)


def main():
    p=argparse.ArgumentParser();p.add_argument('--catalog',type=pathlib.Path,default=pathlib.Path('catalog.json'))
    p.add_argument('--hosts',type=pathlib.Path,default=pathlib.Path('app/src/main/assets/trusted_site_hosts.json'))
    args=p.parse_args()
    errors,stats,active=validate(json.loads(args.catalog.read_text(encoding='utf-8')),
        set(json.loads(args.hosts.read_text(encoding='utf-8'))))
    print(f'Catalog: {active} live listings. Status counts: {dict(stats)}')
    if errors:
        print('\n'.join('ERROR: '+x for x in errors));raise SystemExit(1)
    print('PASS: Required fields, exact app package URLs, trusted domains and bilingual notes')

if __name__=='__main__':main()
