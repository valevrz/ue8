BEGIN;

INSERT INTO Genre (genreid, genre)
SELECT nextval('dbs2_sequence'), 'Science Fiction'
WHERE NOT EXISTS (SELECT 1 FROM Genre WHERE genre = 'Science Fiction');

INSERT INTO Genre (genreid, genre)
SELECT nextval('dbs2_sequence'), 'Mystery'
WHERE NOT EXISTS (SELECT 1 FROM Genre WHERE genre = 'Mystery');

INSERT INTO Genre (genreid, genre)
SELECT nextval('dbs2_sequence'), 'Fantasy'
WHERE NOT EXISTS (SELECT 1 FROM Genre WHERE genre = 'Fantasy');

INSERT INTO Genre (genreid, genre)
SELECT nextval('dbs2_sequence'), 'Comedy'
WHERE NOT EXISTS (SELECT 1 FROM Genre WHERE genre = 'Comedy');

INSERT INTO Genre (genreid, genre)
SELECT nextval('dbs2_sequence'), 'Drama'
WHERE NOT EXISTS (SELECT 1 FROM Genre WHERE genre = 'Drama');

INSERT INTO Person (personid, name)
SELECT nextval('dbs2_sequence'), 'Lena Hart'
WHERE NOT EXISTS (SELECT 1 FROM Person WHERE name = 'Lena Hart');

INSERT INTO Person (personid, name)
SELECT nextval('dbs2_sequence'), 'Marcus Grey'
WHERE NOT EXISTS (SELECT 1 FROM Person WHERE name = 'Marcus Grey');

INSERT INTO Person (personid, name)
SELECT nextval('dbs2_sequence'), 'Nia Sol'
WHERE NOT EXISTS (SELECT 1 FROM Person WHERE name = 'Nia Sol');

INSERT INTO Person (personid, name)
SELECT nextval('dbs2_sequence'), 'Owen Pike'
WHERE NOT EXISTS (SELECT 1 FROM Person WHERE name = 'Owen Pike');

INSERT INTO Person (personid, name)
SELECT nextval('dbs2_sequence'), 'Zora Venn'
WHERE NOT EXISTS (SELECT 1 FROM Person WHERE name = 'Zora Venn');

INSERT INTO Movie (movieid, title, year, type)
SELECT nextval('dbs2_sequence'), 'Echoes of the Distant Sun', 2041, 'C'
WHERE NOT EXISTS (
    SELECT 1
    FROM Movie
    WHERE title = 'Echoes of the Distant Sun'
      AND year = 2041
      AND type = 'C'
);

INSERT INTO MovieGenre (movieid, genreid)
SELECT m.movieid, g.genreid
FROM Movie m
JOIN Genre g ON g.genre IN ('Science Fiction', 'Drama')
WHERE m.title = 'Echoes of the Distant Sun'
  AND m.year = 2041
  AND m.type = 'C'
  AND NOT EXISTS (
      SELECT 1
      FROM MovieGenre mg
      WHERE mg.movieid = m.movieid
        AND mg.genreid = g.genreid
  );

INSERT INTO MovieCharacter (movcharid, movieid, playerid, character, alias, pos)
SELECT nextval('dbs2_sequence'), m.movieid, p.personid, 'Nova Quinn', 'Star Cartographer', 1
FROM Movie m
JOIN Person p ON p.name = 'Lena Hart'
WHERE m.title = 'Echoes of the Distant Sun'
  AND m.year = 2041
  AND m.type = 'C'
  AND NOT EXISTS (
      SELECT 1
      FROM MovieCharacter mc
      WHERE mc.movieid = m.movieid
        AND mc.playerid = p.personid
        AND mc.character = 'Nova Quinn'
        AND mc.alias IS NOT DISTINCT FROM 'Star Cartographer'
        AND mc.pos IS NOT DISTINCT FROM 1
  );

INSERT INTO MovieCharacter (movcharid, movieid, playerid, character, alias, pos)
SELECT nextval('dbs2_sequence'), m.movieid, p.personid, 'Ivo Thorne', NULL, 2
FROM Movie m
JOIN Person p ON p.name = 'Marcus Grey'
WHERE m.title = 'Echoes of the Distant Sun'
  AND m.year = 2041
  AND m.type = 'C'
  AND NOT EXISTS (
      SELECT 1
      FROM MovieCharacter mc
      WHERE mc.movieid = m.movieid
        AND mc.playerid = p.personid
        AND mc.character = 'Ivo Thorne'
        AND mc.alias IS NULL
        AND mc.pos IS NOT DISTINCT FROM 2
  );

INSERT INTO Movie (movieid, title, year, type)
SELECT nextval('dbs2_sequence'), 'Glass Harbor', 2019, 'A'
WHERE NOT EXISTS (
    SELECT 1
    FROM Movie
    WHERE title = 'Glass Harbor'
      AND year = 2019
      AND type = 'A'
);

INSERT INTO MovieGenre (movieid, genreid)
SELECT m.movieid, g.genreid
FROM Movie m
JOIN Genre g ON g.genre IN ('Mystery', 'Drama')
WHERE m.title = 'Glass Harbor'
  AND m.year = 2019
  AND m.type = 'A'
  AND NOT EXISTS (
      SELECT 1
      FROM MovieGenre mg
      WHERE mg.movieid = m.movieid
        AND mg.genreid = g.genreid
  );

INSERT INTO MovieCharacter (movcharid, movieid, playerid, character, alias, pos)
SELECT nextval('dbs2_sequence'), m.movieid, p.personid, 'Mira Vale', 'Harbor Ghost', 1
FROM Movie m
JOIN Person p ON p.name = 'Nia Sol'
WHERE m.title = 'Glass Harbor'
  AND m.year = 2019
  AND m.type = 'A'
  AND NOT EXISTS (
      SELECT 1
      FROM MovieCharacter mc
      WHERE mc.movieid = m.movieid
        AND mc.playerid = p.personid
        AND mc.character = 'Mira Vale'
        AND mc.alias IS NOT DISTINCT FROM 'Harbor Ghost'
        AND mc.pos IS NOT DISTINCT FROM 1
  );

INSERT INTO MovieCharacter (movcharid, movieid, playerid, character, alias, pos)
SELECT nextval('dbs2_sequence'), m.movieid, p.personid, 'Dax Rowan', NULL, 2
FROM Movie m
JOIN Person p ON p.name = 'Owen Pike'
WHERE m.title = 'Glass Harbor'
  AND m.year = 2019
  AND m.type = 'A'
  AND NOT EXISTS (
      SELECT 1
      FROM MovieCharacter mc
      WHERE mc.movieid = m.movieid
        AND mc.playerid = p.personid
        AND mc.character = 'Dax Rowan'
        AND mc.alias IS NULL
        AND mc.pos IS NOT DISTINCT FROM 2
  );

INSERT INTO Movie (movieid, title, year, type)
SELECT nextval('dbs2_sequence'), 'Gilded Thorn', 2023, 'D'
WHERE NOT EXISTS (
    SELECT 1
    FROM Movie
    WHERE title = 'Gilded Thorn'
      AND year = 2023
      AND type = 'D'
);

INSERT INTO MovieGenre (movieid, genreid)
SELECT m.movieid, g.genreid
FROM Movie m
JOIN Genre g ON g.genre IN ('Fantasy', 'Comedy')
WHERE m.title = 'Gilded Thorn'
  AND m.year = 2023
  AND m.type = 'D'
  AND NOT EXISTS (
      SELECT 1
      FROM MovieGenre mg
      WHERE mg.movieid = m.movieid
        AND mg.genreid = g.genreid
  );

INSERT INTO MovieCharacter (movcharid, movieid, playerid, character, alias, pos)
SELECT nextval('dbs2_sequence'), m.movieid, p.personid, 'Aster Fen', 'Thornkeeper', 1
FROM Movie m
JOIN Person p ON p.name = 'Zora Venn'
WHERE m.title = 'Gilded Thorn'
  AND m.year = 2023
  AND m.type = 'D'
  AND NOT EXISTS (
      SELECT 1
      FROM MovieCharacter mc
      WHERE mc.movieid = m.movieid
        AND mc.playerid = p.personid
        AND mc.character = 'Aster Fen'
        AND mc.alias IS NOT DISTINCT FROM 'Thornkeeper'
        AND mc.pos IS NOT DISTINCT FROM 1
  );

INSERT INTO MovieCharacter (movcharid, movieid, playerid, character, alias, pos)
SELECT nextval('dbs2_sequence'), m.movieid, p.personid, 'Edda Vale', NULL, 2
FROM Movie m
JOIN Person p ON p.name = 'Lena Hart'
WHERE m.title = 'Gilded Thorn'
  AND m.year = 2023
  AND m.type = 'D'
  AND NOT EXISTS (
      SELECT 1
      FROM MovieCharacter mc
      WHERE mc.movieid = m.movieid
        AND mc.playerid = p.personid
        AND mc.character = 'Edda Vale'
        AND mc.alias IS NULL
        AND mc.pos IS NOT DISTINCT FROM 2
  );

COMMIT;
