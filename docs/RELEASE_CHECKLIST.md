# ReadNest V1 — Release Checklist

## Product and implementation
- [ ] Core V1 journeys implemented.
- [ ] Offline persistence and migrations verified.
- [ ] Backup export/import and failure safety verified.
- [ ] English (India) and Russian localisation reviewed.
- [ ] Phone and tablet layouts reviewed.
- [ ] Accessibility and empty/error states reviewed.

## Engineering verification
- [ ] Automated unit tests pass.
- [ ] Android release build succeeds.
- [ ] Signed APK produced and signature verified.
- [ ] APK package ID and version verified.
- [ ] Dependency and manifest review completed.
- [ ] No unresolved critical or high-severity release blockers.

## Store preparation
- [ ] Approved app icon and store graphics available.
- [ ] English and Russian listing copy finalised.
- [ ] Privacy disclosures checked against the actual build.
- [ ] RuStore console metadata and age/category declarations reviewed.
- [ ] Owner completes physical-device acceptance.
- [ ] Owner uploads V1 to RuStore.

## Release controls
- Keep version designation at **V1 / 1.0.0** until the owner explicitly confirms the RuStore upload.
- Do not publish or upload on the owner's behalf.
- Do not claim physical acceptance without owner-provided test evidence.
- Keep signing material and passwords out of the repository and logs.
- Use free-only infrastructure and avoid paid APIs or hosted dependencies.
