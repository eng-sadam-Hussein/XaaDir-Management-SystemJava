# XaaDir Attendance Management System — One-Click PostgreSQL Database

This package installs, verifies, and opens the complete XaaDir PostgreSQL database from one Windows launcher:

```text
START_XAADIR_DATABASE.bat
```

The launcher detects PostgreSQL, requests the `postgres` password securely, creates `xaadir_db` when needed, backs up and repairs an incomplete database, runs the full schema, validates all required objects, creates a desktop shortcut, and opens pgAdmin 4.

## Completion checks

- 14 core tables
- 5 reporting views
- 12 core functions
- 4 reference roles
- Primary/foreign keys, checks, unique constraints and indexes
- Attendance validation, locking, corrections and auditing

## Important behavior

- A database that passes all completion checks is opened without deleting its data.
- An incomplete database is backed up to `backups/` before it is rebuilt.
- Logs and the latest status report are written to `logs/`.
- The PostgreSQL password is not stored in the package.

See `README_FIRST.txt`, `docs/DATABASE_DICTIONARY.md`, `docs/BUSINESS_RULES.md`, and `docs/ERD.png` for details.
