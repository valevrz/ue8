package de.hsh.dbs2.imdb.logic;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

import de.hsh.dbs2.imdb.logic.dto.CharacterDTO;
import de.hsh.dbs2.imdb.logic.dto.MovieDTO;
import de.hsh.dbs2.imdb.persistence.*;
import de.hsh.dbs2.imdb.util.DBConnection;

public class MovieManager {

	/**
	 * Ermittelt alle Filme, deren Filmtitel den Suchstring enthaelt.
	 * Wenn der String leer ist, sollen alle Filme zurueckgegeben werden.
	 * Der Suchstring soll ohne Ruecksicht auf Gross-/Kleinschreibung verarbeitet werden.
	 * @param search Suchstring. 
	 * @return Liste aller passenden Filme als MovieDTO
	 * @throws Exception Beschreibt evtl. aufgetretenen Fehler
	 */
	public List<MovieDTO> getMovieList(String search) throws Exception {
		Connection connection = DBConnection.getConnection();
		try {
			List<MovieDTO> movies = new ArrayList<>();
			for (Movie movie : Movie.findByTitle(search)) {
				MovieDTO movieDTO = new MovieDTO();
				movieDTO.setId(movie.getMovieId());
				movieDTO.setTitle(movie.getTitle());
				movieDTO.setYear(movie.getYear());
				movieDTO.setType(movie.getType());
				for (Genre genre : Genre.findByMovieId(movie.getMovieId())) {
					movieDTO.addGenre(genre.getGenre());
				}
				for (MovieCharacter movieCharacter : MovieCharacter.findByMovieId(movie.getMovieId())) {
					CharacterDTO characterDTO = new CharacterDTO();
					characterDTO.setCharacter(movieCharacter.getCharacter());
					characterDTO.setAlias(movieCharacter.getAlias());
					characterDTO.setPlayer(Person.findById(movieCharacter.getPlayerId()).getName());
					movieDTO.addCharacter(characterDTO);
				}
				movies.add(movieDTO);
			}
			connection.commit();
			return movies;
		} catch (Exception | Error failure) {
			try {
				if (connection != null) {
					connection.rollback();
				}
			} catch (Exception | Error rollbackFailure) {
				if (failure != rollbackFailure) {
					failure.addSuppressed(rollbackFailure);
				}
			}
			throw failure;
		}
	}

	/**
	 * Speichert die uebergebene Version des Films neu in der Datenbank oder aktualisiert den
	 * existierenden Film.
	 * Dazu werden die Daten des Films selbst (Titel, Jahr, Typ) beruecksichtigt,
	 * aber auch alle Genres, die dem Film zugeordnet sind und die Liste der Charaktere
	 * auf den neuen Stand gebracht.
	 * @param movieDTO Film-Objekt mit Genres und Charakteren.
	 * @throws Exception Beschreibt evtl. aufgetretenen Fehler
	 */
	public void insertUpdateMovie(MovieDTO movieDTO) throws Exception {		
		Connection connection = DBConnection.getConnection();
		Integer newMovieId = null;
		try {
			Movie movie;
			if (movieDTO.getId() == null) {
				movie = new Movie(movieDTO.getTitle(), movieDTO.getYear(), movieDTO.getType());
				movie.insert();
				newMovieId = movie.getMovieId();
			} else {
				movie = Movie.findById(movieDTO.getId());
				movie.setTitle(movieDTO.getTitle());
				movie.setYear(movieDTO.getYear());
				movie.setType(movieDTO.getType());
				movie.update();
				for (MovieCharacter movieCharacter : MovieCharacter.findByMovieId(movie.getMovieId())) {
					movieCharacter.delete();
				}
				for (MovieGenre movieGenre : MovieGenre.findByMovieId(movie.getMovieId())) {
					movieGenre.delete();
				}
			}
			int movieId = movie.getMovieId();
			for (String genre : movieDTO.getGenres()) {
				int genreId = Genre.findByGenre(genre).getGenreId();
				new MovieGenre(movieId, genreId).insert();
			}
			int position = 0;
			for (CharacterDTO characterDTO : movieDTO.getCharacters()) {
				int playerId = Person.findByName(characterDTO.getPlayer()).getPersonId();
				new MovieCharacter(movieId, playerId, characterDTO.getCharacter(), characterDTO.getAlias(), position++).insert();
			}
			connection.commit();
		} catch (Exception | Error failure) {
			try {
				if (connection != null) {
					connection.rollback();
				}
			} catch (Exception | Error rollbackFailure) {
				if (failure != rollbackFailure) {
					failure.addSuppressed(rollbackFailure);
				}
			}
			throw failure;
		}
		if (newMovieId != null) {
			movieDTO.setId(newMovieId);
		}
	}

	/**
	 * Loescht einen Film aus der Datenbank. Es werden auch alle abhaengigen Objekte geloescht,
	 * d.h. alle Charaktere und alle Genre-Zuordnungen.
	 * @param movieId id des zu löschenden Films
	 * @throws Exception Beschreibt evtl. aufgetretenen Fehler
	 */
	public void deleteMovie(int movieId) throws Exception {
		Connection connection = DBConnection.getConnection();
		try {
			Movie movie = Movie.findById(movieId);
			for (MovieCharacter movieCharacter : MovieCharacter.findByMovieId(movieId)) {
				movieCharacter.delete();
			}
			for (MovieGenre movieGenre : MovieGenre.findByMovieId(movieId)) {
				movieGenre.delete();
			}
			movie.delete();
			connection.commit();
		} catch (Exception | Error failure) {
			try {
				if (connection != null) {
					connection.rollback();
				}
			} catch (Exception | Error rollbackFailure) {
				if (failure != rollbackFailure) {
					failure.addSuppressed(rollbackFailure);
				}
			}
			throw failure;
		}
	}

	/**
	 * Ermittelt alle Daten zu einem Movie (d.h. auch Genres und Charaktere) und
	 * trägt diese Daten in einem MovieDTO-Objekt ein.
	 * @param movieId ID des Films der eingelesen wird.
	 * @return MovieDTO-Objekt mit allen Informationen zu dem Film
	 * @throws Exception Z.B. bei Datenbank-Fehlern oder falls der Movie nicht existiert.
	 */
	public MovieDTO getMovie(int movieId) throws Exception {
		Connection connection = DBConnection.getConnection();
		try {
			Movie movie = Movie.findById(movieId);
			MovieDTO movieDTO = new MovieDTO();
			movieDTO.setId(movie.getMovieId());
			movieDTO.setTitle(movie.getTitle());
			movieDTO.setYear(movie.getYear());
			movieDTO.setType(movie.getType());
			for (Genre genre : Genre.findByMovieId(movie.getMovieId())) {
				movieDTO.addGenre(genre.getGenre());
			}
			for (MovieCharacter movieCharacter : MovieCharacter.findByMovieId(movie.getMovieId())) {
				CharacterDTO characterDTO = new CharacterDTO();
				characterDTO.setCharacter(movieCharacter.getCharacter());
				characterDTO.setAlias(movieCharacter.getAlias());
				characterDTO.setPlayer(Person.findById(movieCharacter.getPlayerId()).getName());
				movieDTO.addCharacter(characterDTO);
			}
			connection.commit();
			return movieDTO;
		} catch (Exception | Error failure) {
			try {
				if (connection != null) {
					connection.rollback();
				}
			} catch (Exception | Error rollbackFailure) {
				if (failure != rollbackFailure) {
					failure.addSuppressed(rollbackFailure);
				}
			}
			throw failure;
		}
	}


}
