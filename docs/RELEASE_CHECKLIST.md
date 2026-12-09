# ReadNest V1 — Release Checklist

## Product and quality
- [x] Library CRUD, search, reading statuses, progress and personal notes.
- [x] Local shelves and book assignment.
- [x] Annual reading goal and progress summary.
- [x] JSON backup export and validated transactional restore.
- [x] English (India) and Russian resources for implemented flows.
- [x] Android unit tests pass in the primary CI workflow.
- [x] Android instrumentation suite passes: 6 test methods, 15 assertions/events reported, 0 skipped and 0 failed (run #2).
- [ ] Phone/tablet layout and accessibility review.

## Security and release engineering
- [x] Release keystore configured through GitHub Actions secrets; secret values remain outside the repository.
- [x] Signed release APK built and signature verified in CI.
- [x] Release certificate SHA-256 fingerprint verified against the expected ReadNest certificate.
- [x] Manifest/privacy review: no declared runtime permissions; automatic Android backup disabled.
- [x] Dependency review: runtime has no third-party dependencies; JUnit and AndroidX test libraries are test-only.
- [x] Instrumentation workflow uses an x86_64 emulator with software CPU translation; it runs automatically for relevant Android source and Gradle changes.
- [ ] Owner physical-device acceptance.
- [ ] RuStore listing metadata, screenshots and final package review.
- [ ] Owner uploads V1 to RuStore and confirms upload.

## Governance
- Keep version designation at **V1 / 1.0.0** until the owner explicitly confirms the V1 upload to RuStore.
- CI success is not a substitute for physical-device acceptance or store review.
- Never claim physical acceptance without owner evidence. Never upload on owner's behalf.
- Keep signing secrets out of the repository and never request their values.
