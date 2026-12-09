# ReadNest

A personal reading and library-management companion for Android.

## V1 product
- Offline personal library: add, edit, search and remove books.
- Reading states: Want to Read, Currently Reading, Completed and Paused.
- Page progress and personal notes.
- User-managed shelves, book assignment and shelf filtering.
- Current-year reading goal based on recorded completion dates.
- User-controlled JSON backup and validated transactional restore.
- English (India) and Russian localisation.
- Phone and tablet support is a release requirement.

## Technical baseline
- Native Kotlin Android application; package `com.readnest.app`.
- SQLite local persistence; current database schema version 3.
- JSON backup envelope schema version 1, with backward-compatible optional completion timestamps.
- No account, server, network permission, cloud sync, advertising or analytics dependency.
- No paid APIs or infrastructure.
- Android CI builds and unit-tests the app, then builds and verifies the signed release APK when signing secrets are configured.\n- A separate Android 35 x86_64 emulator workflow runs SQLite migration and backup/restore instrumentation tests on relevant Android source and Gradle changes.

## Release governance
- RuStore target.
- Keep version designation at **V1 / 1.0.0** until the owner explicitly confirms the V1 upload to RuStore.
- CI success is not a substitute for migration, backup/restore, accessibility, device and release-signing acceptance.
- Physical-device acceptance and store publication remain owner-controlled activities.
- Never commit or request signing secrets.

## Project documents
- [V1 product specification](docs/PRODUCT_SPEC.md)
- [Architecture and data model](docs/ARCHITECTURE.md)
- [Release checklist](docs/RELEASE_CHECKLIST.md)
