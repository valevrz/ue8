package de.hsh.dbs2.imdb.persistence;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import de.hsh.dbs2.imdb.util.DBConnection;

public class MovieGenre {
	
	private final int movieId;
	private final int genreId;

	public MovieGenre(int movieId, int genreId) {
		this.movieId = movieId;
		this.genreId = genreId;
	}

	private MovieGenre(ResultSet rs) throws SQLException {
		this(rs.getInt("movieid"), rs.getInt("genreid"));
	}

	public void insert() throws SQLException {
		String sql = "INSERT INTO MovieGenre (movieid, genreid) VALUES (?, ?)";
		try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
			stmt.setInt(1, movieId);
			stmt.setInt(2, genreId);
			if (stmt.executeUpdate() != 1) {
				throw new SQLException("Film-Genre-Zuordnung konnte nicht eingefuegt werden.");
			}
		}
	}

	public void delete() throws SQLException {
		String sql = "DELETE FROM MovieGenre WHERE movieid = ? AND genreid = ?";
		try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
			stmt.setInt(1, movieId);
			stmt.setInt(2, genreId);
			if (stmt.executeUpdate() != 1) {
				throw new SQLException("Film-Genre-Zuordnung konnte nicht geloescht werden.");
			}
		}
	}

	public static List<MovieGenre> findByMovieId(int movieId) throws SQLException {
		List<MovieGenre> genres = new ArrayList<>();
		String sql = "SELECT movieid, genreid FROM MovieGenre WHERE movieid = ? ORDER BY genreid";
		try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
			stmt.setInt(1, movieId);
			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					genres.add(new MovieGenre(rs));
				}
			}
		}
		return genres;
	}

}
