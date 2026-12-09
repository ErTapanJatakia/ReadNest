# ReadNest — Architecture

## Runtime
- Native Kotlin Android application.
- Package: `com.readnest.app`.
- Minimum SDK 23; compile/target SDK 35.
- UI is currently built programmatically in `MainActivity`.
- Core library operations work offline; the app declares no network permission.

## Local persistence
SQLiteOpenHelper database: `readnest.db`, schema version 3.

### books
- `id`: stable local primary key.
- `title`, `author`, `total_pages`, `current_page`.
- `status`: WANT, READING, COMPLETED or PAUSED.
- `note`: personal note text.
- `created_at`: record creation time.
- `completed_at`: nullable timestamp set when a book first enters Completed; cleared when it leaves Completed.

### shelves and relationships
- `shelves`: unique case-insensitive shelf name and creation timestamp.
- `book_shelves`: many-to-many relationship with foreign keys and cascading deletion. The current editor assigns at most one shelf to a book.

### reading_goals
- One target per calendar year.
- Annual completed count is calculated from `completed_at` within local calendar-year boundaries.
- Older database records and older backups do not contain completion history. Their completion timestamp remains unknown rather than being guessed from creation time; those records remain intact but are not attributed to a particular annual goal.

## Migrations
- v1 to v2 adds shelves, book-shelf relationships and reading goals.
- v2 to v3 adds nullable `completed_at`.
- `LibraryDbInstrumentedTest` creates populated v1 and v2 database fixtures and verifies preservation through v3 upgrade.
- GitHub Actions instrumentation run #2 completed successfully on 9 December 2026: 6 test methods, 15 assertions/events reported, 0 skipped and 0 failed. The workflow executes `connectedDebugAndroidTest` on an x86_64 Android 35 emulator using software CPU translation.

## Backup and restore
- JSON envelope: `ReadNestBackup`, schema version 1.
- Includes books, shelves, shelf relationships and annual goals.
- Completion timestamp is an optional field to preserve compatibility with earlier backups.
- Import validates structure, limits, IDs, statuses and relationship integrity before a transactional replacement.
- Import is explicitly confirmed by the user; failed transactions must preserve the previous library.
- Emulator regression tests cover round-trip preservation, invalid shelf references and malformed JSON without destructive replacement.
- Input stream is capped at 10 MB before parsing.

## Privacy and dependencies
- No account, cloud sync, network access, advertising SDK or analytics SDK.
- Android manifest declares no runtime permissions; automatic Android backup is disabled.
- Runtime dependencies are empty; JUnit and AndroidX test libraries are test-only.
- Keep the dependency footprint restrained and avoid paid services.

## Release signing
- Release signing is configured through environment variables and GitHub Actions secrets only.
- CI expects `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD` and `ANDROID_KEY_ALIAS`; optional `ANDROID_KEY_PASSWORD` defaults to the keystore password.
- The workflow decodes the keystore into the ephemeral runner temp directory, builds the release APK and verifies it with `apksigner`.
- CI checks the resulting certificate SHA-256 digest against the owner-provided ReadNest release certificate fingerprint.
- Keystore bytes and passwords must never be committed or printed in logs.
