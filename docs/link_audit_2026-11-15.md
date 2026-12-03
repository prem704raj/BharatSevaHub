# Catalogue reachability audit — 15 November 2026

The existing link checker was run read-only for 204 catalogue records with an 8-second timeout and no retries. After identifying a Google Play response-size limitation, the 50 active app listings were checked again with a 2 MB response limit and a 12-second timeout. This is a snapshot, not proof of publisher identity, safety, or end-to-end service availability.

- 159 active destinations returned successful responses: 109 in the initial scan and 50 app listings in the corrected follow-up.
- 41 active sites need manual review because of TLS, DNS, timeout, or connection errors; these are not automatically classified as dead.
- Four historical records were skipped. No 404 or 410 was observed.
- Automated reachability no longer changes the human `last_verified` date.

## Sites needing manual review

| Catalogue ID | Observed error |
| --- | --- |
| `igod` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `igod-states` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `sarathi` | ConnectionResetError: [WinError 10054] An existing connection was forcibly closed by the remote host |
| `pmkisan-web` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `pmkisan-status` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `pmkisan-list` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `enam` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: certificate has expired (_ssl.c:1082)> |
| `mofpi-pmfme` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `upsc-results` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `sbi-careers` | TimeoutError: The read operation timed out |
| `rrb-chandigarh` | URLError: <urlopen error [SSL: SSLV3_ALERT_HANDSHAKE_FAILURE] ssl/tls alert handshake failure (_ssl.c:1082)> |
| `rrb-cen` | URLError: <urlopen error [SSL: SSLV3_ALERT_HANDSHAKE_FAILURE] ssl/tls alert handshake failure (_ssl.c:1082)> |
| `india-mapps` | URLError: <urlopen error timed out> |
| `bihar-bpsc` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `bihar-bpsc-calendar` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `up-psc` | TimeoutError: The read operation timed out |
| `arunachal-eservices` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `chandigarh-eservices` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `gujarat-digital` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: Hostname mismatch, certificate is not valid for 'digitalgujarat.g |
| `himachal-himseva` | URLError: <urlopen error [SSL: SSLV3_ALERT_HANDSHAKE_FAILURE] ssl/tls alert handshake failure (_ssl.c:1082)> |
| `mp-services` | URLError: <urlopen error [SSL: UNSAFE_LEGACY_RENEGOTIATION_DISABLED] unsafe legacy renegotiation disabled (_ssl.c:1082)> |
| `nagaland-services` | URLError: <urlopen error _ssl.c:1064: The handshake operation timed out> |
| `wb-edistrict` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `state-lakshadweep` | URLError: <urlopen error timed out> |
| `state-madhya-pradesh` | URLError: <urlopen error [SSL: UNSAFE_LEGACY_RENEGOTIATION_DISABLED] unsafe legacy renegotiation disabled (_ssl.c:1082)> |
| `state-nagaland` | URLError: <urlopen error timed out> |
| `state-punjab` | URLError: <urlopen error [SSL: UNSAFE_LEGACY_RENEGOTIATION_DISABLED] unsafe legacy renegotiation disabled (_ssl.c:1082)> |
| `state-uttarakhand` | URLError: <urlopen error [SSL: UNSAFE_LEGACY_RENEGOTIATION_DISABLED] unsafe legacy renegotiation disabled (_ssl.c:1082)> |
| `appsc-home` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `appsc-results` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `wbpsc-home` | URLError: <urlopen error [SSL: UNSAFE_LEGACY_RENEGOTIATION_DISABLED] unsafe legacy renegotiation disabled (_ssl.c:1082)> |
| `wbpsc-results` | URLError: <urlopen error [SSL: UNSAFE_LEGACY_RENEGOTIATION_DISABLED] unsafe legacy renegotiation disabled (_ssl.c:1082)> |
| `bpsc-results` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `bpsc-marks` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `cbse-results` | URLError: <urlopen error [Errno 11001] getaddrinfo failed> |
| `cbse-results-archive` | URLError: <urlopen error [Errno 11001] getaddrinfo failed> |
| `tn-board-results` | URLError: <urlopen error timed out> |
| `karnataka-board-results` | URLError: <urlopen error timed out> |
| `hssc-jobs` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `hssc-results` | URLError: <urlopen error [SSL: CERTIFICATE_VERIFY_FAILED] certificate verify failed: unable to get local issuer certificate (_ssl.c:1082)> |
| `cbse-results-services` | URLError: <urlopen error [Errno 11001] getaddrinfo failed> |

Test from a normal browser and, where necessary, a different network. Validate the official publisher and destination before changing the catalogue. Do not disable certificate validation to make a check pass.

### Follow-up: e-NAM

On 15 November 2026, the original `https://www.enam.gov.in/` address failed TLS validation in the audit environment. The catalogue now links to `https://enam.gov.in/web/`, which returned HTTP 200 with normal certificate validation. The [government e-governance assessment](https://nceg.gov.in/assets/pdf/NeSDA_Report_2019.pdf) identifies this address as the National Agriculture Market portal; the [2026 Press Information Bureau overview](https://www.pib.gov.in/PressNoteDetails.aspx?ModuleId=3&NoteId=158169&id=158169&lang=1&reg=3) confirms the service and publisher. No login, transaction, or current trading data was tested. The table above records the original audit and is retained as history.

### Follow-up: National Career Service

On 16 November 2026, the former NCS government-vacancies URL redirected to the NCS home page. The current [NCS home page](https://ncs.gov.in/) links to its [government-portals directory](https://ncs.gov.in/devPortalList), which lists employment-related government sites. The catalogue now links directly to that directory. Individual external destinations and applications were not tested.
