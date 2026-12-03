# BharatSeva Hub — Unofficial Indian Public-Service Directory

**Status:** Android debug build and unit tests pass in the current development environment. Search, selected-government filtering, local icon assets and language previews are implemented; device testing and release review remain incomplete. **Not yet a Play Store-ready release.**

> Unofficial directory. Not affiliated with any government body. We only link to official apps and sites.

BharatSeva Hub is a directory for discovering official Indian apps and websites. It never processes identity documents, takes payments, or performs government transactions. Links open on the publisher's own app / Google Play listing or official website. The app itself does **not** represent a government organization. Its own branding does not use a national or state emblem.

## 1. Current catalogue coverage

Source: Phase 0 live-web research on **2026-11-12** (`docs/phase0_report.md`), plus state portals checked on **2026-11-15** (`docs/bihar_sources_2026-11-15.md` and `docs/state_sources_2026-11-15.md`).

- 226 total source records: **48 live apps + 170 live websites**, plus **4 replaced/retired** records and **4 held for publisher-ownership review**.
- 68 additional candidates/gaps in `review_queue` are **not** presented in the app.
- The target of ~100 official apps was **not reached**; additional government-published package IDs need research.
- 36 states/UTs in the coverage table, but dedicated jobs/results coverage is not complete.
- `last_verified` means the official publisher source was researched or reached, **not** that an OTP, booking, result or full transaction worked.
- `languages: []` means unknown destination language support, not that the service is monolingual.

Use `python tools/validate_catalog.py` to verify that required data fields exist and sources are from approved first-party domains and exact Google Play package URLs.

## 2. Project and requirements

- Kotlin + Jetpack Compose, Material 3, MVVM / Hilt, Room, Retrofit + kotlinx-serialization, Coil, WorkManager, DataStore, Chrome Custom Tabs.
- `minSdk = 24`, `targetSdk = 35`, `compileSdk = 35`.
- The wrapper and CI use Gradle **8.9**, with Android Gradle Plugin **8.7.3** and JDK **17**. Internet access is needed for Gradle and dependencies on first sync. The CI workflow has not been run on GitHub from this workspace.
- Android Studio (recent stable release), Android SDK Platform 35, Build Tools for SDK 35.
- No login / analytics SDK / ad SDK. Neither user identity nor searches are sent to any app-controlled backend.

## 3. Open, configure and build

1. Unzip and open the `BharatSevaHub/` folder in Android Studio.
2. Configure Android SDK 35 and Gradle JDK 17.
3. Sync Gradle. The version and distribution checksum used by the wrapper are specified in `gradle/wrapper/gradle-wrapper.properties`.
4. Run: `./gradlew assembleDebug` (macOS/Linux), or `gradlew.bat assembleDebug` (Windows).
5. After a successful build, debug APK is at `app/build/outputs/apk/debug/app-debug.apk`.

**Verification:** On 18 November 2026, the debug APK and Kotlin unit tests passed locally. A focused Android emulator test confirmed catalogue replacement rolls back after a simulated database insert failure and preserves a favourite. Recent emulator checks included Hindi service names, selected-government search and Delhi Metro icons; earlier checks covered onboarding, additional language previews, offline browsing and favourites. Android lint was last recorded on 15 November. These checks do not establish release readiness, full device compatibility, translation quality or availability of external services.

### Optional publisher settings

The app has no invented catalogue hosting URL or fabricated support email. Before publishing, set these in your **local** `gradle.properties` (or CI Gradle properties):

```properties
BHARATSEVA_CATALOG_URL=https://raw.githubusercontent.com/REAL_OWNER/REAL_REPO/main/catalog.json
BHARATSEVA_REPORT_EMAIL=REAL_SUPPORT_EMAIL@example.org
```

Replace both placeholders with destinations you actually control; the examples above are **not functioning endpoints**. An official GitHub Raw URL or Firebase Hosting (`*.web.app` or `*.firebaseapp.com`) can serve remote JSON. The app validates all entries and only accepts trusted government/curated publisher hosts before replacing the cached data. **Do not publish before configuring and testing report email**, or reports will be generated without a recipient.

If no remote URL is set, it works on its bundled offline catalogue; manual refresh is intentionally disabled. Favorites and previously opened entries remain in Room. Avoid linking to a Google Form you do not control.

## 4. Main workflows

- First launch: language selection and mandatory independent-directory disclaimer, followed by Home.
- Home: orange/green brand header, search, state/UT selector, 8 large pastel category tiles, 3 useful-now service cards and visible disclaimer. Shortcuts clearly **do not represent live vacancy trends**.
- Category: search and apps/sites filter. The selected government is changed from Home or Settings.
- Detail: app name, official publisher, plain-language Hindi/English benefit, status, last verification date, open, save, share and broken-link report.
- App open: launch installed package when visible; otherwise `market://details?id=...` and HTTPS Google Play fallback.
- Site open: Chrome Custom Tabs and external ACTION_VIEW fallback; no in-app webview or government login capture.
- Exams: confirmed official NTA/UPSC/GATE/etc. pages from catalogue.
- Jobs & results: source directories, not scraped or unverified real-time recruitment news.
- Saved: favorites + recent links stored on device.
- Settings: English and Hindi plus 19 machine-translated Indian-language previews, light/dark/system, state selection, refresh, privacy policy, disclaimer. Preview translations need native-speaker review; a new or changed remote description falls back to English until translated. Bodo and Kashmiri are not yet supported. Language packs use only bundled files at runtime; `tools/generate_language_previews.py` documents their generation from public UI and catalogue text.
- Service cards and details show an available translated name first and retain the original name for identification; translated identity text is a machine-generated preview.
- Replacement notices: old items excluded from main list; detail of current app lists historical aliases.
- Pull-to-refresh on Home invokes remote sync once hosting is configured.
- Daily WorkManager refresh when the publisher configures a URL (network required).

**Icon policy:** Installed target app icon through `PackageManager` → locally bundled icons from corresponding public Google Play listings in `app/src/main/assets/official_icons/`; websites use vetted site icons from `app/src/main/assets/website_icons/`. CBSE result pages use the board's bundled logo, and reviewed JEE, NEET and CUET pages use the NTA mark shown on their official sites. Other entries show category or illustrative placeholders. Bundled assets were visually screened to exclude obvious national and state emblems. Provenance and SHA-256 checksums are recorded in the adjacent `official_icons.json` and `website_icons.json` files. Images are not fetched from Play or websites at runtime. Publisher rights and current artwork should be checked before release; website icon coverage remains incomplete.

## 5. Update and publish the catalogue

1. Edit `catalog.json` at the project root. Keep every required field and genuine `source_url`. For new `.com` or other non-`.gov.in/.nic.in/.ac.in` official domains, **manually validate ownership** and add the exact host to `app/src/main/assets/trusted_site_hosts.json` with a code review.
2. Run `python tools/validate_catalog.py`.
3. Run `python tools/check_links.py --catalog catalog.json` from the root on a networked machine (details below).
4. Copy the validated copy into the offline assets: `cp catalog.json app/src/main/assets/catalog.json` (Windows: use `copy`).
5. Commit and push `catalog.json` to the *real* repository/hosting URL you configured. Devices that have synced will use Room cache offline; newly installed devices start with the bundled copy.
6. Historical/merged/dead/unverified items are excluded from active browse; never claim unverified items are available.

## 6. Link checker

`tools/check_links.py` uses Python standard-library `urllib` with a browser-like User-Agent, retries, timeout, and up to four workers. Typical usage:

```bash
python tools/check_links.py --catalog catalog.json
python tools/check_links.py --catalog catalog.json --dry-run --max-items 5
python -m unittest discover -s tools/tests -v
```

It writes `tools/link_report.json`, `tools/link_report.md`, `check_status` and `last_checked`. HTTP reachability does not establish publisher ownership, so `last_verified` is retained until a person reviews the official source. A link that returns 404/410 is set `unverified` (hidden) pending manual validation; 403/timeout/temporary server failures are labeled `needs_manual_check`, **not dead**. Redirects from a specific page to a home page or another host also need manual review, but do not automatically hide the listing. Historical merged links remain unchanged. It never automatically asserts that an OTP, booking or other user workflow is functional.

The read-only 16 November 2026 snapshot and remaining manual-review items are in `docs/link_audit_2026-11-16.md`.
The focused 17 November results-page check is in `docs/results_link_audit_2026-11-17.md`; certificate and network failures there need review, not automatic removal.

`.github/workflows/android-build.yml` defines a **networked** CI build/test job for when you upload this project to GitHub; it has not run yet.

`.github/workflows/link-check.yml` runs daily, syncs the bundled offline copy, pushes catalogue changes, and opens/updates a GitHub issue if manual review is required. Configure Actions write permissions; protected branches may need a pull-request flow instead. Run manually on a fork before enabling scheduled commits.

## 7. Mockups and docs

- Fourteen updated **concept previews, not emulator screenshots**, in `design/mockups/`: Splash+disclaimer, Home, Category, Detail, Exams, Jobs & Results, Settings × light/dark. All now use the reference image 1 visual language rather than the original generic design.
- `design/screen_overview.png` updated contact sheet, `design/reference_user_home.png` the user-supplied reference, and `design/make_mockups.py` to recreate concept previews. `docs/design_redesign.md` documents the new components and tokens.
- `docs/phase0_report.md` includes all 71 unresolved items and coverage gaps. **The fresh design does not increase catalogue verification coverage.**
- `docs/privacy_policy.md`, `docs/play_store_listing.md`, `docs/build_verification.md`.

## 8. Before Play Store publication (mandatory)

1. Obtain a real support email, actual privacy-policy hosted URL, and confirmed remote catalogue host.
2. Complete **Android Studio Gradle sync, debug/release builds, emulator and real-device tests** (Android 7, 10, 13, 15), screen reader and keyboard accessibility, Bengali/Hindi native copy QA, dark theme, offline + process death, package visibility, Custom Tabs, no-email-client fallback and app install fallback.
3. Reconfirm publisher identities and every link; run link checker online and investigate all `needs_manual_check` entries and state coverage gaps.
4. Review Google Play Developer Policy for government-service impersonation, third-party intellectual property and metadata claims. Do not show state/national emblems or claim government affiliation.
5. Set your actual signing configuration and complete Data Safety/privacy declarations. The bundled source contains no secrets or upload key.

This is **source project delivery**, not a guarantee of a fully verified production build or live service availability.
