-- DESTRUCTIVE: explicitly removes the application tables, their data and sequence.
-- Run only in the intended PostgreSQL schema; this is not part of schema.sql.
BEGIN;

DROP TABLE IF EXISTS MovieGenre;
DROP TABLE IF EXISTS MovieCharacter;
DROP TABLE IF EXISTS Movie;
DROP TABLE IF EXISTS Person;
DROP TABLE IF EXISTS Genre;
DROP SEQUENCE IF EXISTS dbs2_sequence;

COMMIT;
