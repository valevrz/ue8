package de.hsh.dbs2.imdb.logic;

import de.hsh.dbs2.imdb.persistence.Genre;
import de.hsh.dbs2.imdb.util.DBConnection;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

public class GenreManager {

	/**
	 * Ermittelt eine vollstaendige Liste aller in der Datenbank abgelegten Genres
	 * Die Genres werden alphabetisch sortiert zurueckgeliefert.
	 * @return Alle Genre-Namen als String-Liste
	 * @throws Exception error describing e.g. the database problem
	 */
	public List<String> getGenres() throws Exception {
		Connection connection = DBConnection.getConnection();
		try {
			List<String> genres = new ArrayList<>();
			for (Genre genre : Genre.findAll()) {
				genres.add(genre.getGenre());
			}
			connection.commit();
			return genres;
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
