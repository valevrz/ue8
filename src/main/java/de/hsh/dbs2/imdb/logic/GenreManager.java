package de.hsh.dbs2.imdb.logic;

import de.hsh.dbs2.imdb.util.EMFSingleton;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;

public class GenreManager {

	/**
	 * Ermittelt eine vollstaendige Liste aller in der Datenbank abgelegten Genres
	 * Die Genres werden alphabetisch sortiert zurueckgeliefert.
	 * @return Alle Genre-Namen als String-Liste
	 * @throws Exception error describing e.g. the database problem
	 */
    public List<String> getGenres() throws Exception {
        EntityManager em = EMFSingleton.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            List<String> genres = em.createQuery(
                            "SELECT g.genre FROM Genre g ORDER BY g.genre ASC", String.class)
                    .getResultList();
            tx.commit();
            return genres;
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
