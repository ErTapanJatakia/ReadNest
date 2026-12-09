# ReadNest V1 — Release Checklist

- [x] Library CRUD, search, reading statuses, progress and personal notes.
- [x] Local shelves and book assignment.
- [x] Annual reading goal and progress summary.
- [x] JSON backup export and validated transactional restore.
- [x] English (India) and Russian resources for implemented flows.
- [x] Latest feature-batch CI build, unit tests and debug APK artifact upload pass (run #9).
- [ ] Pass Android-emulator instrumentation suite for populated v1/v2 migrations, annual completion tracking and backup/restore regression (suite added; latest run pending).
- [ ] Phone/tablet layout and accessibility review.
- [ ] Configure ReadNest signing secrets (`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`; optional `ANDROID_KEY_PASSWORD`), then build and verify signed release APK.
- [ ] Privacy, manifest and dependency review.
- [ ] Owner physical-device acceptance and RuStore upload.

Keep version V1 / 1.0.0 until owner confirms RuStore upload. Never claim physical acceptance without owner evidence. Never upload on owner's behalf. Keep signing secrets out of repository.