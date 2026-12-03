# BharatSeva Hub — Phase 0 Research Report

**Research performed:** 12 November 2026
**Product:** Unofficial government apps and websites directory (working name)

**Mandatory app disclaimer:**

> Unofficial directory. Not affiliated with any government body. We only link to official apps and sites.

## Catalogue deliverable

- **50 app entries marked live** and **150 website entries marked live**; **200** entries usable in the main directory under the current web-search evidence policy.
- **3 historical/merged app entries** and **1 merged/retired web entry**: retained for replacement notices; excluded from main recommendations.
- **204 total catalogued entries** and **71 unverified or deliberately excluded candidates/service gaps** in `review_queue`.
- **36 states and UTs** included in coverage table: **35** with verified state services portal or homepage, **12** with a targeted state jobs portal, **11** with a targeted state results portal.
- **V1 target shortfall:** target ~100 apps / ~150 sites. Verified sites target achieved; **50 additional official app package IDs still need research**. State-level job/result coverage also remains incomplete.

### By category (catalogued entries)

| Category | Apps | Sites | Total |
|---|---:|---:|---:|
| Documents | 11 | 15 | 26 |
| Education | 4 | 4 | 8 |
| Exams | 0 | 18 | 18 |
| Farming | 4 | 6 | 10 |
| Health | 4 | 3 | 7 |
| Jobs | 1 | 18 | 19 |
| Money | 1 | 7 | 8 |
| Results | 1 | 20 | 21 |
| State Services | 2 | 54 | 56 |
| Travel | 17 | 4 | 21 |
| Welfare | 8 | 2 | 10 |

### Key research findings

1. **RailOne** (`org.cris.aikyam`) is the recommended consolidated railway app. IRCTC Rail Connect remains listed for reserved tickets; NTES and RailMadad can be accessed through RailOne as well. Do not claim that NTES/RailMadad packages were removed when their listings remain present.
2. **UTS on Mobile** (`com.cris.utsmobile`) has an official Play Store description saying it was discontinued on **1 March 2026** and should point to RailOne.
3. **ECINET** (`in.gov.eci.app`) is the newer unified ECI app. Legacy ECI Voter Helpline and KYC apps have replacement notices rather than primary placement.
4. **services.india.gov.in** was discontinued effective **15 May 2026** after migration to the National Portal of India (`india.gov.in`).
5. Newer **UIDAI Aadhaar** (`in.gov.uidai.pehchaan`) was confirmed, but the **older mAadhaar** package and its status were not definitively confirmed.
6. **CBSE 2026 results** and several current state board / PSC results pages were verified from official sites during the research, including BPSC, APPSC, WBPSC, UKPSC, PSEB, TN board, Karnataka board, HSSC and Gujarat board.

### Market and competitors — five lines

1. **UMANG** is the clearest official national super-app competitor; BharatSeva should be a navigation aid, not an attempt to copy government transactions.
2. **Gov.in AppStore** (`mapps.mgov.gov.in`) already curates government apps, but the proposed app can emphasize direct Google Play packages and plain-language reasons to use each.
3. **National Portal of India** (`india.gov.in`) and its government directory (`igod.gov.in`) already list services and government bodies, creating established discovery alternatives.
4. **DigiLocker** is focused on digital documents; BharatSeva can link to it as a complementary service rather than duplicate identity/document storage.
5. **Unofficial Sarkari/result aggregators** compete for search traffic, but package-level publisher checks, dated source URLs, Hindi/English microcopy and broken-link reporting offer a clear trust-focused distinction.

### Verification standard / important limitations

- Each published app URL is an exact Google Play package listing by its observed package ID; each website URL is an official department/institution domain, `.gov.in`, `.nic.in`, `.ac.in`, or an official provider domain seen in public web results.
- For this Phase 0 pass, **live means an official page or Play Store listing was found via live web research on 12 November 2026**. It does **not** mean a real user login, OTP, ticket purchase, result lookup or Android install succeeded. Some web search crawls predate 12 November 2026; this is the date of the research review, not a blanket end-to-end availability certification.
- The catalog deliberately keeps `languages: []` when destination-supported languages are not audited. This means **unknown**, not English-only or Hindi-only. `why_helpful` text has English and Hindi for every catalogued entry but needs native-language QA before release.
- Sites that block bots or time out should be **manually reviewed** rather than marked dead. A Python daily link checker is specifically reserved for Phase 3.
- `review_queue` entries are **not active catalogue entries**; they lack guaranteed owner/package/source fields by design until verified. No guessed URL/package ID has been inserted for them.
- Not yet checked: end-to-end services, consumer suitability for every deep link, Play installability on Android 7.0, link persistence, precise supported languages, and screenshots.

### State/UT coverage

| State/UT | State portal | Jobs | Results |
|---|:---:|:---:|:---:|
| Andaman and Nicobar Islands | Yes | No | No |
| Andhra Pradesh | Yes | Yes | Yes |
| Arunachal Pradesh | Yes | No | No |
| Assam | Yes | No | No |
| Bihar | Yes | Yes | Yes |
| Chandigarh | Yes | Yes | No |
| Chhattisgarh | Yes | No | No |
| Dadra and Nagar Haveli and Daman and Diu | Yes | No | No |
| Delhi | Yes | No | No |
| Goa | Yes | No | No |
| Gujarat | Yes | No | Yes |
| Haryana | Yes | Yes | Yes |
| Himachal Pradesh | Yes | No | No |
| Jammu and Kashmir | Yes | No | No |
| Jharkhand | Yes | No | No |
| Karnataka | Yes | No | Yes |
| Kerala | Yes | No | Yes |
| Ladakh | Yes | No | No |
| Lakshadweep | Yes | No | No |
| Madhya Pradesh | Yes | No | No |
| Maharashtra | Yes | No | No |
| Manipur | Yes | No | No |
| Meghalaya | Yes | No | No |
| Mizoram | No | Yes | Yes |
| Nagaland | Yes | No | No |
| Odisha | Yes | Yes | No |
| Puducherry | Yes | Yes | No |
| Punjab | Yes | No | Yes |
| Rajasthan | Yes | Yes | No |
| Sikkim | Yes | No | No |
| Tamil Nadu | Yes | Yes | Yes |
| Telangana | Yes | No | No |
| Tripura | Yes | No | No |
| Uttar Pradesh | Yes | Yes | No |
| Uttarakhand | Yes | Yes | Yes |
| West Bengal | Yes | Yes | Yes |

## Every unverified / excluded item and coverage gap

These are candidates or required coverage gaps, **not links that will appear in the app**. A name-only item remains a candidate until an official owner, current destination and evidence source are verified.

| # | Item or gap | Type | State | Why excluded / what is missing |
|---:|---|---|---|---|
| 1 | mAadhaar (legacy) | app | central | Exact current official Play package and replacement status not confirmed; newer Aadhaar app verified. |
| 2 | Jeevan Pramaan (Android Play package) | app | central | Official portal confirms app exists but its exact Play package was not validated. |
| 3 | MyFASTag (NHAI) | app | central | IHMCL confirms an app but exact live official package ID not established. |
| 4 | e-NAM Android app | app | central | Official department documentation says package in.gov.enam; a live matching Play listing was not verified. |
| 5 | National Scholarship Portal OTR app | app | central | NSP official portal references the app but exact live package ID is unverified. |
| 6 | CoWIN standalone Android app | app | central | CoWIN FAQ warns there is no authorised standalone registration app; use official website. |
| 7 | AadhaarFaceRD | app | central | Official dependency but headless support service; not an independently useful citizen-facing app. |
| 8 | GSRTC Live Tracking (private vendor) | app | Gujarat | Google Play publisher is a private vendor; formal government ownership/authorisation not independently verified. |
| 9 | BusIndia | app | central | Official product of a private bus-booking company, not an official government-owned app. |
| 10 | Hyderabad Metro Guide | app | Telangana | Play Store explicitly says unaffiliated with Hyderabad Metro government bodies. |
| 11 | eOffice government internal app | app | central | Not a citizen-facing public service; excluded intentionally. |
| 12 | Poshan Tracker field-worker app | app | central | For authorised Anganwadi/government workers rather than ordinary citizens. |
| 13 | UPSRTC MIS field-worker app | app | Uttar Pradesh | Internal staff information system, not a citizen app. |
| 14 | Andaman and Nicobar Islands official state recruitment / PSC portal | site | Andaman and Nicobar Islands | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 15 | Andaman and Nicobar Islands official state result portal | site | Andaman and Nicobar Islands | No current official board/PSC result page verified for this state/UT. |
| 16 | Arunachal Pradesh official state recruitment / PSC portal | site | Arunachal Pradesh | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 17 | Arunachal Pradesh official state result portal | site | Arunachal Pradesh | No current official board/PSC result page verified for this state/UT. |
| 18 | Assam official state recruitment / PSC portal | site | Assam | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 19 | Assam official state result portal | site | Assam | No current official board/PSC result page verified for this state/UT. |
| 20 | Chandigarh official state result portal | site | Chandigarh | No current official board/PSC result page verified for this state/UT. |
| 21 | Chhattisgarh official state recruitment / PSC portal | site | Chhattisgarh | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 22 | Chhattisgarh official state result portal | site | Chhattisgarh | No current official board/PSC result page verified for this state/UT. |
| 23 | Dadra and Nagar Haveli and Daman and Diu official state recruitment / PSC portal | site | Dadra and Nagar Haveli and Daman and Diu | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 24 | Dadra and Nagar Haveli and Daman and Diu official state result portal | site | Dadra and Nagar Haveli and Daman and Diu | No current official board/PSC result page verified for this state/UT. |
| 25 | Delhi official state recruitment / PSC portal | site | Delhi | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 26 | Delhi official state result portal | site | Delhi | No current official board/PSC result page verified for this state/UT. |
| 27 | Goa official state recruitment / PSC portal | site | Goa | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 28 | Goa official state result portal | site | Goa | No current official board/PSC result page verified for this state/UT. |
| 29 | Gujarat official state recruitment / PSC portal | site | Gujarat | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 30 | Himachal Pradesh official state recruitment / PSC portal | site | Himachal Pradesh | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 31 | Himachal Pradesh official state result portal | site | Himachal Pradesh | No current official board/PSC result page verified for this state/UT. |
| 32 | Jammu and Kashmir official state recruitment / PSC portal | site | Jammu and Kashmir | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 33 | Jammu and Kashmir official state result portal | site | Jammu and Kashmir | No current official board/PSC result page verified for this state/UT. |
| 34 | Jharkhand official state recruitment / PSC portal | site | Jharkhand | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 35 | Jharkhand official state result portal | site | Jharkhand | No current official board/PSC result page verified for this state/UT. |
| 36 | Karnataka official state recruitment / PSC portal | site | Karnataka | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 37 | Kerala official state recruitment / PSC portal | site | Kerala | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 38 | Ladakh official state recruitment / PSC portal | site | Ladakh | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 39 | Ladakh official state result portal | site | Ladakh | No current official board/PSC result page verified for this state/UT. |
| 40 | Lakshadweep official state recruitment / PSC portal | site | Lakshadweep | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 41 | Lakshadweep official state result portal | site | Lakshadweep | No current official board/PSC result page verified for this state/UT. |
| 42 | Madhya Pradesh official state recruitment / PSC portal | site | Madhya Pradesh | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 43 | Madhya Pradesh official state result portal | site | Madhya Pradesh | No current official board/PSC result page verified for this state/UT. |
| 44 | Maharashtra official state recruitment / PSC portal | site | Maharashtra | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 45 | Maharashtra official state result portal | site | Maharashtra | No current official board/PSC result page verified for this state/UT. |
| 46 | Manipur official state recruitment / PSC portal | site | Manipur | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 47 | Manipur official state result portal | site | Manipur | No current official board/PSC result page verified for this state/UT. |
| 48 | Meghalaya official state recruitment / PSC portal | site | Meghalaya | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 49 | Meghalaya official state result portal | site | Meghalaya | No current official board/PSC result page verified for this state/UT. |
| 50 | Mizoram primary citizen-service portal | site | Mizoram | No current authoritative URL and reachable official service page verified. |
| 51 | Nagaland official state recruitment / PSC portal | site | Nagaland | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 52 | Nagaland official state result portal | site | Nagaland | No current official board/PSC result page verified for this state/UT. |
| 53 | Odisha official state result portal | site | Odisha | No current official board/PSC result page verified for this state/UT. |
| 54 | Puducherry official state result portal | site | Puducherry | No current official board/PSC result page verified for this state/UT. |
| 55 | Punjab official state recruitment / PSC portal | site | Punjab | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 56 | Rajasthan official state result portal | site | Rajasthan | No current official board/PSC result page verified for this state/UT. |
| 57 | Sikkim official state recruitment / PSC portal | site | Sikkim | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 58 | Sikkim official state result portal | site | Sikkim | No current official board/PSC result page verified for this state/UT. |
| 59 | Telangana official state recruitment / PSC portal | site | Telangana | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 60 | Telangana official state result portal | site | Telangana | No current official board/PSC result page verified for this state/UT. |
| 61 | Tripura official state recruitment / PSC portal | site | Tripura | Exact current vacancy/PSC landing page not verified; use NCS government vacancies in the meantime. |
| 62 | Tripura official state result portal | site | Tripura | No current official board/PSC result page verified for this state/UT. |
| 63 | Uttar Pradesh official state result portal | site | Uttar Pradesh | No current official board/PSC result page verified for this state/UT. |
| 64 | UGC-NET live 2026 notification/result deep link | site | central | Deep link not verified in this research pass. |
| 65 | NEET-PG live 2026 result portal | site | central | Exact National Board of Examinations result page not verified. |
| 66 | MUDRA direct loan application portal | site | central | Official loan application destination not confirmed; avoid impostor portals. |
| 67 | JanSamarth government credit portal | site | central | Current official operational status and owner not cross-checked. |
| 68 | Digi Yatra participating airports list | site | central | Current official participating-airport landing page not checked. |
| 69 | State PDS/ration-card portals (other states) | site | central | State-specific department endpoints not individually verified; do not infer from ONORC scheme existence. |
| 70 | State board/university result portals (other states) | site | central | Institution-by-institution official result link checks remain incomplete. |
| 71 | Additional state buses and metro apps | app | central | Unverified developers/package IDs omitted rather than invented. |

## Selected public sources for independent verification

- RailOne — https://play.google.com/store/apps/details?id=org.cris.aikyam
- IRCTC Rail Connect — https://play.google.com/store/apps/details?id=cris.org.in.prs.ima
- UTS discontinuation — https://play.google.com/store/apps/details?id=com.cris.utsmobile
- New Aadhaar — https://play.google.com/store/apps/details?id=in.gov.uidai.pehchaan
- ECINET — https://play.google.com/store/apps/details?id=in.gov.eci.app
- Gov.in AppStore — https://mapps.mgov.gov.in/
- Andhra Pradesh PSC current results — https://portal-psc.ap.gov.in/HomePages/Results_New
- Tripura e-District — https://edistrict.tripura.gov.in/
- Jammu & Kashmir e-UNNAT — https://eunnat.jk.gov.in/
- CBSE results — https://results.cbse.nic.in/
- West Bengal PSC results — https://psc.wb.gov.in/results.jsp
- Punjab school board results — https://www.pseb.ac.in/results/

## Handoff to Phase 1

Next phase is **design only, after user approval**. Do not generate Android code or link checker until their own respective phases. Preserve the exact disclaimer and exclude all status `merged`, `unverified`, `dead` entries from the main search/list, while displaying approved replacement notices where relevant.
