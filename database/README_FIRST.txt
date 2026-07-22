XAADIR ATTENDANCE MANAGEMENT SYSTEM - ONE CLICK DATABASE
========================================================

MAIN FILE
---------
Double-click:

    START_XAADIR_DATABASE.bat

WHAT IT DOES AUTOMATICALLY
--------------------------
1. Finds PostgreSQL 14-18 on Windows.
2. Asks for the postgres password once (hidden input).
3. Connects to PostgreSQL on localhost:5432.
4. Creates xaadir_db if it does not exist.
5. Checks whether the database is complete.
6. If an incomplete database contains tables, it creates a safety backup first.
7. Rebuilds only an incomplete database.
8. Installs all schema objects through sql\00_RUN_ALL.sql.
9. Validates 14 tables, 5 views, 12 core functions and 4 roles.
10. Creates a desktop shortcut named "XaaDir Database".
11. Opens pgAdmin 4 automatically.

IMPORTANT
---------
- Extract the ZIP before double-clicking the BAT file.
- Do not run the BAT file from inside the ZIP preview.
- The password is not written to the scripts or saved in this folder.
- A complete existing database is opened without deleting its data.
- An incomplete database is backed up before automatic repair/rebuild.
- Backups are stored in the backups folder.
- Logs and the latest health summary are stored in the logs folder.

DATABASE CONTENT
----------------
- 14 normalized core tables
- Primary keys and foreign keys
- Check and unique constraints
- 29 performance/uniqueness indexes
- 29 triggers
- 12 core functions
- 5 reporting views
- Role reference data
- Attendance workflow rules
- Audit history using JSONB

PGADMIN
-------
After pgAdmin opens, navigate to:

    Servers > PostgreSQL 17 > Databases > xaadir_db

If xaadir_db is not visible immediately, right-click Databases and select Refresh.
