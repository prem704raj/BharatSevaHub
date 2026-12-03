import hashlib
import json
from pathlib import Path
import unittest
from urllib.parse import urlparse

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / 'app/src/main/assets'


class IconProvenanceTest(unittest.TestCase):
    def test_bundled_icons_match_listing_and_recorded_checksums(self):
        entries = {e['id']: e for e in json.loads((ASSETS / 'catalog.json').read_text(encoding='utf-8'))['entries']}
        apps = json.loads((ASSETS / 'official_icons.json').read_text(encoding='utf-8'))
        sites = json.loads((ASSETS / 'website_icons.json').read_text(encoding='utf-8'))
        self.assertTrue(apps)
        self.assertTrue(sites)
        for package, meta in apps.items():
            entry = entries[meta['entry_id']]
            self.assertEqual(entry['package_id'], package)
            self.assertEqual(entry['url'], meta['listing_url'])
            self.assertEqual(hashlib.sha256((ASSETS / 'official_icons' / (package + '.png')).read_bytes()).hexdigest(), meta['sha256'])
        for entry_id, meta in sites.items():
            entry = entries[entry_id]
            self.assertEqual(entry['url'], meta['website'])
            self.assertEqual(urlparse(entry['url']).hostname, urlparse(meta['icon_url']).hostname)
            self.assertEqual(hashlib.sha256((ASSETS / 'website_icons' / (entry_id + '.png')).read_bytes()).hexdigest(), meta['sha256'])


if __name__ == '__main__':
    unittest.main()
