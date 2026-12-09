# ReadNest V1 — Product Specification

## Purpose

Provide a calm, dependable personal reading space that works offline and makes it easy to maintain a personal library and reading habit.

## Core user journeys

### Add and organise a book
- Create a book manually.
- Store title and author; optionally record ISBN, publisher, publication year, page count, genre, and a personal rating.
- Edit or remove a book with a clear confirmation for destructive actions.
- Assign books to one or more user-managed shelves or categories.

### Manage reading status
- Set a book to Want to Read, Currently Reading, Completed, or Paused.
- Keep a single current page per book.
- Validate page progress against total pages when a total is known.
- Record completion without losing the final page count.

### Capture notes
- Add, edit, and delete private notes linked to a book.
- Store notes locally; no account or synchronisation requirement.

### Build a reading habit
- Set an annual reading target.
- Show completed-book count and progress towards the target.
- Keep goal calculations transparent and based on locally stored completed books.

### Protect personal data
- Export a JSON backup through Android's document picker.
- Import only after validating format, version, identifiers, and relationships.
- Explain whether import merges or replaces data before applying it; never silently overwrite.

## V1 navigation

- Home: reading overview, current book, goal progress, and recent activity.
- My Library: all books with search, filters, and status.
- Shelves: user-defined collections.
- Notes: notes associated with books.
- Goals: target and progress.

## Localisation

- English (India) is the default locale.
- Russian is supported.
- All user-facing strings must be resource-backed.
- Dates and numbers should follow the active locale.

## Explicitly out of V1

- Online book catalogue or external metadata API.
- User accounts, cloud sync, social feeds, and public profiles.
- Paid services, subscriptions, advertisements, and analytics SDKs.
- OCR, barcode lookup requiring a network service, and AI-generated summaries.

These exclusions keep V1 genuinely offline-first and free to operate.
