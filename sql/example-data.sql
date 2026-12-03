-- Optional example data. Run after schema.sql; duplicate names cause a rollback.
BEGIN;

DO $$
DECLARE
    example_genre_id integer := nextval('dbs2_sequence');
    example_movie_id integer := nextval('dbs2_sequence');
    example_person_id integer := nextval('dbs2_sequence');
    example_character_id integer := nextval('dbs2_sequence');
BEGIN
    INSERT INTO Genre (genreid, genre) VALUES (example_genre_id, 'Adventure');
    INSERT INTO Movie (movieid, title, year, type)
        VALUES (example_movie_id, 'Example Movie', 2020, 'C');
    INSERT INTO Person (personid, name) VALUES (example_person_id, 'Example Actor');
    INSERT INTO MovieCharacter (movcharid, movieid, playerid, character, alias, pos)
        VALUES (example_character_id, example_movie_id, example_person_id, 'Explorer', NULL, NULL);
    INSERT INTO MovieGenre (movieid, genreid) VALUES (example_movie_id, example_genre_id);
END;
$$;

COMMIT;
