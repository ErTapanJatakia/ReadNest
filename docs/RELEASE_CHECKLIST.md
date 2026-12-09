# ReadNest V1 — Release Checklist

- [x] Library CRUD, search, reading statuses, progress and personal notes.
- [x] Local shelves and book assignment.
- [x] Annual reading goal and progress summary.
- [x] JSON backup export and validated transactional restore.
- [x] English (India) and Russian resources for implemented flows.
- [x] Latest feature-batch CI build, unit tests and debug APK artifact upload pass (run #9).
- [ ] Verify schema upgrades from v1 and v2 with populated data; legacy completed books retain their records but have no inferred completion date, so they do not distort annual goal totals.
- [ ] Phone/tablet layout and accessibility review.
- [ ] Signed release APK and signature verification.
- [ ] Privacy, manifest and dependency review.
- [ ] Owner physical-device acceptance and RuStore upload.

Keep version V1 / 1.0.0 until owner confirms RuStore upload. Never claim physical acceptance without owner evidence. Never upload on owner's behalf. Keep signing secrets out of repository.