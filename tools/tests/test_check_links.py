import copy
import pathlib
import sys
import unittest
import urllib.error
import io
from unittest.mock import patch

sys.path.insert(0,str(pathlib.Path(__file__).resolve().parents[1]))
from check_links import Check, check_entry, safe_redirect, update_catalog, fetch

APP={'id':'railone','type':'app','package_id':'org.cris.aikyam',
     'url':'https://play.google.com/store/apps/details?id=org.cris.aikyam',
     'status':'live','last_verified':'2026-11-12'}
SITE={'id':'jobs','type':'site','url':'https://ssc.gov.in/',
      'status':'live','last_verified':'2026-11-12'}

class LinkCheckerTests(unittest.TestCase):
    def test_app_listing_confirmed(self):
        result=check_entry(APP,retries=0,get=lambda u,t:(200,u,'some package org.cris.aikyam'),pause=lambda n:None)
        self.assertEqual(result.result,'ok')
    def test_play_without_package_not_claimed_verified(self):
        result=check_entry(APP,retries=0,get=lambda u,t:(200,u,'consent page only'),pause=lambda n:None)
        self.assertEqual(result.result,'needs_manual_check')
    def test_play_listing_with_late_package_metadata(self):
        class FakeResponse(io.BytesIO):
            status = 200
            def geturl(self): return APP['url']
        payload = b' ' * 1_100_000 + APP['package_id'].encode()
        with patch('urllib.request.urlopen', return_value=FakeResponse(payload)):
            self.assertEqual(check_entry(APP, retries=0, get=fetch).result, 'ok')
    def test_403_is_not_dead(self):
        def blocked(url,timeout):raise urllib.error.HTTPError(url,403,'Forbidden',{},None)
        result=check_entry(SITE,retries=0,get=blocked,pause=lambda n:None)
        self.assertEqual(result.result,'needs_manual_check')
    def test_404_is_unverified(self):
        def missing(url,timeout):raise urllib.error.HTTPError(url,404,'Not Found',{},None)
        result=check_entry(SITE,retries=0,get=missing,pause=lambda n:None)
        self.assertEqual(result.result,'unverified')
    def test_timeout_is_manual(self):
        def time_out(url,timeout):raise TimeoutError('temporarily blocked')
        result=check_entry(SITE,retries=1,get=time_out,pause=lambda n:None)
        self.assertEqual(result.result,'needs_manual_check')
    def test_redirect_guard(self):
        self.assertFalse(safe_redirect('https://ssc.gov.in/', 'https://fake.example/', 'site'))
    def test_specific_page_redirected_to_home_requires_review(self):
        entry={**SITE,'url':'https://www.ncs.gov.in/pages/govt-job-vacancies.aspx'}
        result=check_entry(entry,retries=0,get=lambda u,t:(200,'https://ncs.gov.in/','home'))
        self.assertEqual(result.result,'needs_manual_check')
        self.assertEqual(result.final_url,'https://ncs.gov.in/')
    def test_www_and_trailing_slash_redirect_is_still_reachable(self):
        entry={**SITE,'url':'https://www.example.gov.in/services'}
        result=check_entry(entry,retries=0,get=lambda u,t:(200,'https://example.gov.in/services/','services'))
        self.assertEqual(result.result,'ok')
    def test_redirect_to_another_official_host_requires_review(self):
        entry={**SITE,'url':'https://first.gov.in/' }
        result=check_entry(entry,retries=0,get=lambda u,t:(200,'https://other.gov.in/','home'))
        self.assertEqual(result.result,'needs_manual_check')
    def test_home_redirect_does_not_hide_listing(self):
        doc={'entries':[copy.deepcopy(SITE)],'stats':{}}
        update_catalog(doc,[Check('jobs','needs_manual_check',200,'home redirect')],'2026-11-16')
        self.assertEqual(doc['entries'][0]['status'],'live')
    def test_preserve_verified_date_on_403(self):
        doc={'entries':[copy.deepcopy(SITE)],'stats':{}}
        update_catalog(doc,[Check('jobs','needs_manual_check',403,'bot check')],'2026-11-13')
        self.assertEqual(doc['entries'][0]['last_verified'],'2026-11-12')
        self.assertEqual(doc['entries'][0]['status'],'live')
    def test_http_success_does_not_claim_new_publisher_verification(self):
        doc={'entries':[copy.deepcopy(SITE)],'stats':{}}
        update_catalog(doc,[Check('jobs','ok',200,'reachable')],'2026-11-15')
        self.assertEqual(doc['entries'][0]['last_verified'],'2026-11-12')
        self.assertEqual(doc['entries'][0]['last_checked'],'2026-11-15')
        self.assertEqual(doc['entries'][0]['check_status'],'ok')
    def test_404_removes_from_active(self):
        doc={'entries':[copy.deepcopy(SITE)],'stats':{}}
        update_catalog(doc,[Check('jobs','unverified',404,'not found')],'2026-11-13')
        self.assertEqual(doc['entries'][0]['status'],'unverified')
    def test_merged_retains_status(self):
        historical={**SITE,'status':'merged'}
        result=check_entry(historical,retries=0,get=lambda u,t:None,pause=lambda n:None)
        self.assertEqual(result.result,'skipped')

if __name__=='__main__':unittest.main()
