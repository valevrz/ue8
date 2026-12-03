package de.hsh.dbs2.imdb.persistence;

import de.hsh.dbs2.imdb.util.DBConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Person {

	// in this setting, Persons are not updated, thus the attributes are final
	// else we would need setters, an update-method, etc.
	private Integer personId;
	private final String name;

	private Person(int personId, String name) {
		this.personId = personId;
		this.name = name;
	}
	
	private Person(ResultSet rs) throws SQLException {
		this(rs.getInt("personid"), rs.getString("name"));
	}

	public Person(String name) {
		personId = null;
		this.name = name;
	}

	public Integer getPersonId() {
		return personId;
	}

	public String getName() {
		return name;
	}


	public void insert() throws SQLException {
		if (personId != null) {
			throw new SQLException("Person ist bereits gespeichert.");
		}
		int id = PersistenceHelper.getId();
		String sql = "INSERT INTO Person (personid, name) VALUES (?, ?)";
		try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
			stmt.setInt(1, id);
			stmt.setString(2, name);
			if (stmt.executeUpdate() != 1) {
				throw new SQLException("Person konnte nicht eingefuegt werden.");
			}
		}
		personId = id;
	}

	public void delete() throws SQLException {
		if (personId == null) {
			throw new SQLException("Person ist nicht gespeichert.");
		}
		String sql = "DELETE FROM Person WHERE personid = ?";
		try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
			stmt.setInt(1, personId);
			if (stmt.executeUpdate() != 1) {
				throw new SQLException("Person konnte nicht geloescht werden: " + personId);
			}
		}
	}

	public static Person findById(int personId) throws SQLException, DoesNotExistException {
		String sql = "SELECT personid, name FROM Person WHERE personid = ?";
		try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
			stmt.setInt(1, personId);
			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return new Person(rs);
				}
			}
		}
		throw new DoesNotExistException("Person nicht gefunden: " + personId);
	}

	public static List<Person> findByNamePart(String name) throws SQLException {
		List<Person> persons = new ArrayList<>();
		String sql = "SELECT personid, name FROM Person WHERE strpos(lower(name), lower(?)) > 0 ORDER BY name, personid";
		try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
			stmt.setString(1, name);
			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					persons.add(new Person(rs));
				}
			}
		}
		return persons;
	}

	public static Person findByName(String name) throws SQLException, DoesNotExistException {
		String sql = "SELECT personid, name FROM Person WHERE name = ?";
		try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
			stmt.setString(1, name);
			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return new Person(rs);
				}
			}
		}
		throw new DoesNotExistException("Person nicht gefunden: " + name);
	}

}
