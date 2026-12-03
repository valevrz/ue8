package de.hsh.dbs2.imdb.persistence;

import de.hsh.dbs2.imdb.util.DBConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Genre {

	private Integer genreId;
	private final String genre;
	
	private Genre(int genreId, String genre) {
		this.genreId = genreId;
		this.genre = genre;
	}

	private Genre(ResultSet rs) throws SQLException {
		this(rs.getInt("genreid"), rs.getString("genre"));
	}

	public Genre(String genre) {
        this.genreId = null;
		this.genre = genre;
    }

    public Integer getGenreId() {
		return genreId;
	}

	public String getGenre() {
		return genre;
	}

	public void insert() throws SQLException {
		if (genreId != null) {
			throw new SQLException("Genre ist bereits gespeichert.");
		}
		int id = PersistenceHelper.getId();
		String sql = "INSERT INTO Genre (genreid, genre) VALUES (?, ?)";
		try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
			stmt.setInt(1, id);
			stmt.setString(2, genre);
			if (stmt.executeUpdate() != 1) {
				throw new SQLException("Genre konnte nicht eingefuegt werden.");
			}
		}
		genreId = id;
	}

	public void delete() throws SQLException {
		if (genreId == null) {
			throw new SQLException("Genre ist nicht gespeichert.");
		}
		String sql = "DELETE FROM Genre WHERE genreid = ?";
		try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
			stmt.setInt(1, genreId);
			if (stmt.executeUpdate() != 1) {
				throw new SQLException("Genre konnte nicht geloescht werden: " + genreId);
			}
		}
	}
	/** Factory-Methoden **/
	
	public static List<Genre> findAll() throws SQLException {
		List<Genre> genres = new ArrayList<>();
		String sql = "SELECT genreid, genre FROM Genre ORDER BY genre, genreid";
		try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql);
			 ResultSet rs = stmt.executeQuery()) {
			while (rs.next()) {
				genres.add(new Genre(rs));
			}
		}
		return genres;
	}
	
	public static List<Genre> findByMovieId(int movieId) throws SQLException {
		List<Genre> genres = new ArrayList<>();
		String sql = "SELECT g.genreid, g.genre FROM Genre g JOIN MovieGenre mg ON mg.genreid = g.genreid WHERE mg.movieid = ? ORDER BY g.genre, g.genreid";
		try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
			stmt.setInt(1, movieId);
			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					genres.add(new Genre(rs));
				}
			}
		}
		return genres;
	}

	public static Genre findByGenre(String genre) throws SQLException, DoesNotExistException {
		String sql = "SELECT genreid, genre FROM Genre WHERE genre = ?";
		try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
			stmt.setString(1, genre);
			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return new Genre(rs);
				}
			}
		}
		throw new DoesNotExistException("Genre nicht gefunden: " + genre);
	}

}
