-- Run once while connected to the default `postgres` database.
-- PostgreSQL does not support CREATE DATABASE inside a transaction.
-- Skip this file when xaadir_db already exists.

CREATE DATABASE xaadir_db
    WITH
    OWNER = postgres
    ENCODING = 'UTF8'
    TEMPLATE = template0;
