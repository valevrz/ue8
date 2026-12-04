package de.hsh.dbs2.imdb.logic;

import de.hsh.dbs2.imdb.entities.Genre;
import de.hsh.dbs2.imdb.entities.Movie;
import de.hsh.dbs2.imdb.entities.MovieCharacter;
import de.hsh.dbs2.imdb.entities.Person;
import de.hsh.dbs2.imdb.logic.dto.CharacterDTO;
import de.hsh.dbs2.imdb.logic.dto.MovieDTO;
import de.hsh.dbs2.imdb.util.EMFSingleton;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MovieManager {

    /**
     * Ermittelt alle Filme, deren Filmtitel den Suchstring enthaelt.
     * Wenn der String leer ist, sollen alle Filme zurueckgegeben werden.
     * Der Suchstring soll ohne Ruecksicht auf Gross-/Kleinschreibung verarbeitet werden.
     *
     * @param search Suchstring.
     * @return Liste aller passenden Filme als MovieDTO
     * @throws Exception Beschreibt evtl. aufgetretenen Fehler
     */
    public List<MovieDTO> getMovieList(String search) throws Exception {
        EntityManager em = EMFSingleton.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            List<Movie> movieEntities;
            if (search == null || search.isBlank()) {
                movieEntities = em.createQuery(
                                "SELECT m FROM Movie m ORDER BY m.title ASC", Movie.class)
                        .getResultList();
            } else {
                movieEntities = em.createQuery(
                                "SELECT m FROM Movie m WHERE LOWER(m.title) LIKE :search ORDER BY m.title ASC", Movie.class)
                        .setParameter("search", "%" + search.toLowerCase() + "%")
                        .getResultList();
            }

            List<MovieDTO> movies = new ArrayList<>();
            for (Movie movie : movieEntities) {
                movies.add(toMovieDTO(movie));
            }
            tx.commit();
            return movies;
        } catch (Exception | Error failure) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw failure;
        } finally {
            em.close();
        }
    }

    /**
     * Speichert die uebergebene Version des Films neu in der Datenbank oder aktualisiert den
     * existierenden Film.
     * Dazu werden die Daten des Films selbst (Titel, Jahr, Typ) beruecksichtigt,
     * aber auch alle Genres, die dem Film zugeordnet sind und die Liste der Charaktere
     * auf den neuen Stand gebracht.
     *
     * @param movieDTO Film-Objekt mit Genres und Charakteren.
     * @throws Exception Beschreibt evtl. aufgetretenen Fehler
     */
    public void insertUpdateMovie(MovieDTO movieDTO) throws Exception {
        EntityManager em = EMFSingleton.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Movie movie;
            if (movieDTO.getId() == null) {
                movie = new Movie(movieDTO.getTitle(), movieDTO.getType(), movieDTO.getYear());
                em.persist(movie);
            } else {
                movie = em.find(Movie.class, movieDTO.getId());
                if (movie == null) {
                    throw new IllegalArgumentException("Movie with ID " + movieDTO.getId() + " not found.");
                }
                movie.setTitle(movieDTO.getTitle());
                movie.setYear(movieDTO.getYear());
                movie.setType(movieDTO.getType());

                // Alte Genre-Verknuepfungen sauber loesen
                for (Genre oldGenre : new ArrayList<>(movie.getGenres())) {
                    movie.removeGenre(oldGenre);
                }
                // Alte Charaktere entfernen (werden durch orphanRemoval = true aus der DB geloescht)
                for (MovieCharacter oldChar : new ArrayList<>(movie.getCharacters())) {
                    movie.removeCharacter(oldChar);
                }
                // Flush erzwingen, damit alte Eintraege vor dem Neuanlegen aus der DB entfernt sind
                em.flush();
            }

            // Neue Genres zuordnen
            for (String genreName : movieDTO.getGenres()) {
                Genre genre = em.createQuery(
                                "SELECT g FROM Genre g WHERE g.genre = :genre", Genre.class)
                        .setParameter("genre", genreName)
                        .getSingleResult();
                movie.addGenre(genre);
            }

            // Neue Charaktere zuordnen
            int position = 0;
            for (CharacterDTO characterDTO : movieDTO.getCharacters()) {
                Person person = em.createQuery(
                                "SELECT p FROM Person p WHERE p.name = :name", Person.class)
                        .setParameter("name", characterDTO.getPlayer())
                        .getSingleResult();
                MovieCharacter mc = new MovieCharacter(
                        characterDTO.getCharacter(),
                        characterDTO.getAlias(),
                        position++,
                        movie,
                        person
                );
                movie.addCharacter(mc);
            }

            tx.commit();
            if (movieDTO.getId() == null) {
                movieDTO.setId(movie.getMovieID());
            }
        } catch (Exception | Error failure) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw failure;
        } finally {
            em.close();
        }
    }

    /**
     * Loescht einen Film aus der Datenbank. Es werden auch alle abhaengigen Objekte geloescht,
     * d.h. alle Charaktere und alle Genre-Zuordnungen.
     *
     * @param movieId id des zu loeschenden Films
     * @throws Exception Beschreibt evtl. aufgetretenen Fehler
     */
    public void deleteMovie(int movieId) throws Exception {
        EntityManager em = EMFSingleton.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Movie movie = em.find(Movie.class, movieId);
            if (movie != null) {
                // Genre-Zuordnungen auf beiden Seiten bereinigen
                for (Genre genre : new ArrayList<>(movie.getGenres())) {
                    movie.removeGenre(genre);
                }
                // Durch cascade = CascadeType.ALL & orphanRemoval = true werden auch alle MovieCharacters geloescht
                em.remove(movie);
            }
            tx.commit();
        } catch (Exception | Error failure) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw failure;
        } finally {
            em.close();
        }
    }

    /**
     * Ermittelt alle Daten zu einem Movie (d.h. auch Genres und Charaktere) und
     * traegt diese Daten in einem MovieDTO-Objekt ein.
     *
     * @param movieId ID des Films der eingelesen wird.
     * @return MovieDTO-Objekt mit allen Informationen zu dem Film
     * @throws Exception Z.B. bei Datenbank-Fehlern oder falls der Movie nicht existiert.
     */
    public MovieDTO getMovie(int movieId) throws Exception {
        EntityManager em = EMFSingleton.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Movie movie = em.find(Movie.class, movieId);
            if (movie == null) {
                throw new IllegalArgumentException("Movie with ID " + movieId + " not found.");
            }
            MovieDTO movieDTO = toMovieDTO(movie);
            tx.commit();
            return movieDTO;
        } catch (Exception | Error failure) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw failure;
        } finally {
            em.close();
        }
    }

    /**
     * Hilfsmethode zum Uebertragen einer Movie-Entity in ein MovieDTO.
     */
    private MovieDTO toMovieDTO(Movie movie) {
        MovieDTO movieDTO = new MovieDTO();
        movieDTO.setId(movie.getMovieID());
        movieDTO.setTitle(movie.getTitle());
        movieDTO.setYear(movie.getYear());
        movieDTO.setType(movie.getType());

        for (Genre genre : movie.getGenres()) {
            movieDTO.addGenre(genre.getGenre());
        }

        // Charaktere nach Position sortieren (null-sicher)
        List<MovieCharacter> sortedCharacters = new ArrayList<>(movie.getCharacters());
        sortedCharacters.sort(Comparator.comparing(
                MovieCharacter::getPosition,
                Comparator.nullsLast(Comparator.naturalOrder())
        ));

        for (MovieCharacter mc : sortedCharacters) {
            CharacterDTO characterDTO = new CharacterDTO();
            characterDTO.setCharacter(mc.getCharacter());
            characterDTO.setAlias(mc.getAlias());
            characterDTO.setPlayer(mc.getPerson().getName());
            movieDTO.addCharacter(characterDTO);
        }

        return movieDTO;
    }
}