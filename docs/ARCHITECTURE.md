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
- Migration must be verified against populated v1 and v2 databases before release.

## Backup and restore
- JSON envelope: `ReadNestBackup`, schema version 1.
- Includes books, shelves, shelf relationships and annual goals.
- Completion timestamp is an optional field to preserve compatibility with earlier backups.
- Import validates structure, limits, IDs, statuses and relationship integrity before a transactional replacement.
- Import is explicitly confirmed by the user; failed transactions must preserve the previous library.
- Input stream is capped at 10 MB before parsing.

## Privacy and dependencies
- No account, cloud sync, network access, advertising SDK or analytics SDK.
- Android automatic backup is disabled; users control JSON export and restore.
- Keep the dependency footprint restrained and avoid paid services.
