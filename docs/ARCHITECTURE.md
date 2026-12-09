# ReadNest — Architecture

## Application structure

Use a native Kotlin Android application with a clear separation between:
- UI and navigation
- Domain models and validation
- Repository interfaces
- Local persistence
- Backup and restore
- Reminder/goal presentation, where applicable

Prefer Android platform capabilities and a restrained dependency set. Do not introduce paid services or a server dependency.

## Initial domain model

### Book
- Stable local ID
- Title (required)
- Author (optional)
- ISBN, publisher, publication year (optional)
- Genre/category (optional)
- Total pages (optional, positive when present)
- Current page (non-negative; cannot exceed total pages when known)
- Reading status
- Personal rating (optional, bounded)
- Created and updated timestamps

### Shelf
- Stable local ID
- Name (required and unique after trimming, case-insensitive)
- Optional description
- Sort order

### BookShelf
- Book-to-shelf relationship
- Unique pair constraint

### ReadingNote
- Stable local ID
- Book ID
- Note text (required)
- Created and updated timestamps

### ReadingGoal
- Goal year
- Target completed-book count (positive)
- Created and updated timestamps

## Persistence and integrity

- Persist data locally.
- Use stable IDs and database migrations.
- Enforce foreign-key relationships where appropriate.
- Deleting a book must handle dependent notes and shelf links predictably.
- Avoid destructive schema changes; migrations must preserve existing user data.

## Backup format

- Versioned JSON envelope.
- Include export timestamp and application backup schema version.
- Validate all IDs, required fields, enum values, sizes, and relationships before restore.
- Reject malformed or unsupported backups with a clear error.
- Restore must be transactional; a failed import must leave existing data intact.

## Quality requirements

- No network access required for core journeys.
- Responsive layouts for phones and tablets.
- UI strings externalised for English (India) and Russian.
- Unit tests for validation, progress calculations, and backup parsing.
- Automated build and test workflow should run only on relevant source changes.
