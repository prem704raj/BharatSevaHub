# Delivery verification — 13 November 2026 (historical)

> **Current status, 15 November 2026:** The debug APK, Kotlin unit tests and
> Android lint have since passed in the local Android SDK environment. Limited
> emulator checks were performed; external transactions, all translations,
> real-device compatibility, release signing and Play policy review remain
> unverified. The older generation-environment limitations below are retained
> as historical context and do not describe the latest build.

## Successfully checked in generation environment

- Read Phase 0 `catalog.json` and research report; did not invent new apps, URL targets or Play package IDs.
- Verified `catalog.json` schema and official-host / exact Google Play package URL format with `tools/validate_catalog.py`.
- Verified **204 records**: 50 active Play listings + 150 active websites; 4 merged/retired entries; 71 research queue entries are not surfaced in active list.
- Confirmed every entry has bilingual help, owner, date and `source_url`.
- Generated 14 separate PNG UI mockups and a contact sheet.
- Included bundled offline catalogue and 53 original illustrative per-package PNG icon files.
- Ran Python offline link-check unit tests. (See test output in `docs/test_results.txt`.)
- Compiled the tiny auditable Java distribution-bootstrap JAR for Gradle 8.9 and pinned the official ZIP SHA-256.

## Not verified here

- Android `./gradlew assembleDebug` or `testDebugUnitTest`: **not possible here** without Android SDK, Gradle distribution, and Maven networking. This is not a passed build. See `docs/gradle_attempt.txt`.
- Android device/runtime installation and all UI interactions.
- Real Play Store package installability, third-party site logins/booking/results, or daily link checker against all live URLs.
- Real remote catalogue updates (needs publisher-owned URL) and broken-link email delivery (needs publisher address).
- Google Play policy review, Data Safety declaration and release signing.
- Exact supported languages within linked third-party apps (catalogue `languages` field currently blank where not confirmed).

Do not market this ZIP as a production-ready / successfully built APK. Re-run all checks in a networked Android development environment before release.

## Reference design redesign (13 November 2026)

- Native Compose UI replaced (not just reskinned) to follow the new user-supplied orange/green header and eight pastel category tile reference; all detail, category, exam, jobs, saved and settings surfaces follow the same visual system.
- `design/reference_user_home.png` is the supplied design target; `design/screen_overview.png` and 14 `design/mockups/*.png` are updated **concept renders, not screenshots of a running app**.
- Updated the original abstract app icon ribbon, maintained the explicit unofficial disclaimer and retained all backend / catalogue features.
- Ran `python tools/validate_catalog.py`: PASS, 200 active-source records; 4 historical/merged retained.
- Ran `python -m unittest discover -s tools/tests -v`: **14 tests PASS** (9 link checker + 5 static UI/design checks). The UI checks are static; they do not verify Compose compilation.
- Ran a native Kotlin parser pass with `kotlinc` but AndroidX imports cannot be resolved without the Android SDK/dependency artifacts. No standalone Compose compilation is claimed.
- Attempted `./gradlew assembleDebug` again: failed to bootstrap Gradle 8.9 from `services.gradle.org` in this restricted container, see `docs/gradle_redesign_attempt.txt`. No APK has been generated and emulator screenshots are unavailable.
- Before production: compile via Android Studio with internet/SDK; review small-device spacing and compare real screenshot to supplied `design/reference_user_home.png`, test night mode, TalkBack, Hindi, deep links, package launch and report fallback.
