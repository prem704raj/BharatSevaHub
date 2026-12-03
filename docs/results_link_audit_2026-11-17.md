# BharatSeva Hub link review — 2026-11-17

Checked: **22** · Needs review: **10**

Automated checks are not proof of service uptime. 403, timeouts and bot blocks are not treated as dead.

This is a snapshot of the 22 live Results-category listings at the time of the check. The check itself did not change the catalogue. Twelve checks returned HTTP success; ten require further review. The checker uses Python's certificate trust configuration on this machine. For the Rajasthan board page, a separate Windows `curl.exe -I` check returned HTTP 200 with certificate verification enabled on 17 November 2026. This is evidence of access from that environment, not a guarantee for every device or network. The Python certificate failure remains recorded below for investigation.

Subsequent manual review on 17 November: the CBSE homepage is reachable and points its Results button to `results.digilocker.gov.in`, which returned HTTP 403 from this environment. The main CBSE results listing was changed to the official CBSE homepage, where users can find that button. The archive and e-services entries remain as recorded below for further review. This does not establish that the DigiLocker result destination works on every network.

- **UPSC Results** (`upsc-results`): `needs_manual_check` · HTTP `n/a` · URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)>
  - URL: https://cms.upsc.gov.in/results/
  - Verification source: https://cms.upsc.gov.in/results/
- **Andhra Pradesh PSC Results** (`appsc-results`): `needs_manual_check` · HTTP `n/a` · URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)>
  - URL: https://portal-psc.ap.gov.in/HomePages/Results_New
  - Verification source: https://portal-psc.ap.gov.in/HomePages/Results_New
- **West Bengal PSC Results** (`wbpsc-results`): `needs_manual_check` · HTTP `n/a` · URLError: <urlopen error [SSL: UNSAFE_LEGACY_RENEGOTIATION_DISABLED] unsafe legacy renegotiation disabled (_ssl.c:1082)>
  - URL: https://psc.wb.gov.in/results.jsp
  - Verification source: https://psc.wb.gov.in/results.jsp
- **CBSE Examination Results** (`cbse-results`): `needs_manual_check` · HTTP `n/a` · URLError: <urlopen error [Errno 11001] getaddrinfo failed>
  - URL: https://results.cbse.nic.in/
  - Verification source: https://results.cbse.nic.in/
- **CBSE Result Archives** (`cbse-results-archive`): `needs_manual_check` · HTTP `n/a` · URLError: <urlopen error [Errno 11001] getaddrinfo failed>
  - URL: https://results.cbse.nic.in/archive/
  - Verification source: https://results.cbse.nic.in/archive/
- **Tamil Nadu Board Results** (`tn-board-results`): `needs_manual_check` · HTTP `n/a` · URLError: <urlopen error timed out>
  - URL: https://tnresults.nic.in/
  - Verification source: https://tnresults.nic.in/
- **Karnataka School Examination Results** (`karnataka-board-results`): `needs_manual_check` · HTTP `n/a` · URLError: <urlopen error [Errno 11001] getaddrinfo failed>
  - URL: https://karresults.nic.in/
  - Verification source: https://karresults.nic.in/
- **Haryana Staff Selection Results** (`hssc-results`): `needs_manual_check` · HTTP `n/a` · URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)>
  - URL: https://www.hssc.gov.in/result
  - Verification source: https://www.hssc.gov.in/result
- **CBSE Result e-Services** (`cbse-results-services`): `needs_manual_check` · HTTP `n/a` · URLError: <urlopen error [Errno 11001] getaddrinfo failed>
  - URL: https://results.cbse.nic.in/e-services/
  - Verification source: https://results.cbse.nic.in/e-services/
- **RBSE 2026 Results** (`rajasthan-board-results-2026`): `needs_manual_check` · HTTP `n/a` · URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: self-signed certificate in certificate chain (_ssl.c:1082)>
  - URL: https://rajeduboard.rajasthan.gov.in/RESULT2026/Result2026.htm
  - Verification source: https://rajeduboard.rajasthan.gov.in/RESULT2026/Result2026.htm

Review each item manually before labeling it permanently dead or editing official URLs.
