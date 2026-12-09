# ReadNest

A personal reading and library-management companion for Android.

ReadNest helps readers organise their books, manage reading lists, track reading progress, keep personal notes, and build consistent reading habits.

## Product direction

- **Platform:** Android (phone and tablet)
- **Release target:** RuStore
- **Release designation:** V1 / 1.0.0 until the owner confirms the V1 upload to RuStore
- **Languages:** English (India) and Russian
- **Architecture:** Offline-first; local data remains usable without an account or network connection
- **Infrastructure:** Free-only; no paid APIs, servers, or cloud dependencies

## V1 scope

1. Personal book library with title, author, optional metadata, and user-defined categories.
2. Reading lists and shelves.
3. Reading states: Want to Read, Currently Reading, Completed, and Paused.
4. Reading progress with current page and total pages.
5. Personal notes attached to a book.
6. Reading goals and simple progress summaries.
7. Local persistence and user-controlled JSON backup/restore.

## Engineering principles

- Native Android implementation with a small, maintainable dependency footprint.
- Local-first data model and reliable migrations.
- Validation for imported backups; never silently overwrite user data.
- Accessible layouts for compact phones and larger tablets.
- Localised user-facing strings; no hard-coded UI copy.
- No analytics or advertising SDKs by default.

## Project documents

- [V1 product specification](docs/PRODUCT_SPEC.md)
- [Architecture and data model](docs/ARCHITECTURE.md)
- [Release checklist](docs/RELEASE_CHECKLIST.md)

## Status

Repository foundation initialised. Implementation, automated verification, signing, and RuStore readiness remain to be completed and evidenced. Physical-device acceptance and store publication are separate release activities.
