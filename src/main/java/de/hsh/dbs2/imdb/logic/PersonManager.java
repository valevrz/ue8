package de.hsh.dbs2.imdb.logic;

import de.hsh.dbs2.imdb.entities.Person;
import de.hsh.dbs2.imdb.util.EMFSingleton;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;

public class PersonManager {

    /**
     * Liefert eine Liste aller Personen, deren Name den Suchstring enthaelt.
     *
     * @param name Suchstring
     * @return Liste mit passenden Personennamen, die in der Datenbank eingetragen sind.
     * @throws Exception Beschreibt evtl. aufgetretenen Fehler
     */
    public List<String> getPersonList(String name) throws Exception {
        EntityManager em = EMFSingleton.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            String pattern = (name == null) ? "%" : "%" + name.toLowerCase() + "%";
            List<String> persons = em.createQuery(
                            "SELECT p.name FROM Person p WHERE LOWER(p.name) LIKE :pattern ORDER BY p.name ASC", String.class)
                    .setParameter("pattern", pattern)
                    .getResultList();
            tx.commit();
            return persons;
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
     * Liefert die ID einer Person, deren Name genau name ist. Wenn die Person nicht existiert,
     * wird eine Exception geworfen.
     *
     * @param name Exakter Name der Person
     * @return ID der Person
     * @throws Exception Beschreibt evtl. aufgetretenen Fehler
     */
    public int getPerson(String name) throws Exception {
        EntityManager em = EMFSingleton.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Person person = em.createQuery(
                            "SELECT p FROM Person p WHERE p.name = :name", Person.class)
                    .setParameter("name", name)
                    .getSingleResult();
            int personId = person.getPersonID();
            tx.commit();
            return personId;
        } catch (Exception | Error failure) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw failure;
        } finally {
            em.close();
        }
    }
}