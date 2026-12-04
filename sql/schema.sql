-- Empty setup; run in the intended PostgreSQL schema. Existing objects are not replaced.
-- To explicitly remove this application's objects first, use reset.sql separately.
BEGIN;

CREATE SEQUENCE movie_seq AS integer;
CREATE SEQUENCE genre_seq AS integer;
CREATE SEQUENCE person_seq AS integer;
CREATE SEQUENCE movchar_seq AS integer;

CREATE TABLE Genre (
    genreid integer PRIMARY KEY,
    genre text NOT NULL UNIQUE
);

CREATE TABLE Movie (
    movieid integer PRIMARY KEY,
    title text NOT NULL,
    year integer NOT NULL,
    type text NOT NULL
);

CREATE TABLE Person (
    personid integer PRIMARY KEY,
    name text NOT NULL UNIQUE
);

CREATE TABLE MovieCharacter (
    movcharid integer PRIMARY KEY,
    movieid integer NOT NULL REFERENCES Movie(movieid),
    playerid integer NOT NULL REFERENCES Person(personid),
    character text NOT NULL,
    alias text,
    pos integer
);

CREATE TABLE MovieGenre (
    movieid integer NOT NULL REFERENCES Movie(movieid),
    genreid integer NOT NULL REFERENCES Genre(genreid),
    PRIMARY KEY (movieid, genreid)
);

COMMIT;
