import copy
import json
from pathlib import Path
import re
import sys
import unittest

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / 'tools'))
from validate_catalog import JURISDICTIONS, validate


class CatalogValidationTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.catalog = json.loads((ROOT / 'catalog.json').read_text(encoding='utf-8'))
        cls.hosts = set(json.loads((ROOT / 'app/src/main/assets/trusted_site_hosts.json').read_text(encoding='utf-8')))
        cls.site = next(e for e in cls.catalog['entries'] if e['type'] == 'site' and e['status'] == 'live')

    def errors_for(self, *entries):
        return validate({'schema_version': 1, 'entries': list(entries)}, self.hosts)[0]

    def test_jurisdictions_match_android(self):
        source = (ROOT / 'app/src/main/java/com/bharatseva/hub/data/Jurisdictions.kt').read_text(encoding='utf-8')
        values = re.search(r'val states = listOf\((.*?)\)', source, re.S).group(1)
        self.assertEqual(JURISDICTIONS, set(re.findall(r'"([^"]+)"', values)) | {'central'})

    def test_rejects_empty_or_non_live_catalogue(self):
        self.assertTrue(self.errors_for())
        self.assertTrue(self.errors_for(dict(self.site, status='dead')))
        self.assertFalse(self.errors_for(self.site))

    def test_rejects_invalid_website_fields(self):
        for changes in ({'package_id': 'com.other.app'}, {'state': 'All India'},
                        {'replaced_by': self.site['id']}, {'name': 'x' * 161},
                        {'url': 'https://ssc.gov.in:8443/'}):
            with self.subTest(changes=changes):
                self.assertTrue(self.errors_for(dict(self.site, **changes)))

    def test_bundled_catalogue_is_valid(self):
        self.assertEqual([], validate(copy.deepcopy(self.catalog), self.hosts)[0])

    def test_malformed_documents_report_errors_without_crashing(self):
        for doc in (None, [], {'entries': None}, {'entries': [None], 'schema_version': 1},
                    {'entries': [dict(self.site, id=None)], 'schema_version': 1},
                    {'entries': [dict(self.site, state=[])], 'schema_version': 1},
                    {'entries': [dict(self.site, url='https://[invalid')], 'schema_version': 1}):
            with self.subTest(doc=doc):
                self.assertTrue(validate(doc, self.hosts)[0])


if __name__ == '__main__':
    unittest.main()
