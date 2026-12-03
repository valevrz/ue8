package de.hsh.dbs2.imdb.logic;

import de.hsh.dbs2.imdb.persistence.Person;
import de.hsh.dbs2.imdb.util.DBConnection;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

public class PersonManager {

	/**
	 * Liefert eine Liste aller Personen, deren Name den Suchstring enthaelt.
	 * @param name Suchstring
	 * @return Liste mit passenden Personennamen, die in der Datenbank eingetragen sind.
	 * @throws Exception Beschreibt evtl. aufgetretenen Fehler
	 */
	public List<String> getPersonList(String name) throws Exception {
		Connection connection = DBConnection.getConnection();
		try {
			List<String> persons = new ArrayList<>();
			for (Person person : Person.findByNamePart(name)) {
				persons.add(person.getName());
			}
			connection.commit();
			return persons;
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
	 * Liefert die ID einer Person, deren Name genau name ist. Wenn die Person nicht existiert,
	 * wird eine Exception geworfen.
	 * @param name Exakter Name der Person
	 * @return ID der Person
	 * @throws Exception Beschreibt evtl. aufgetretenen Fehler
	 */
	public int getPerson(String name) throws Exception {
		Connection connection = DBConnection.getConnection();
		try {
			int personId = Person.findByName(name).getPersonId();
			connection.commit();
			return personId;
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
