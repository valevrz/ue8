package de.hsh.dbs2.imdb.util;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

public class EMFSingleton {
	
	private static EntityManagerFactory emf;
	
	static {
		try {
			Map<String, String> overrideProps = new HashMap<>();
			overrideProps.put("jakarta.persistence.jdbc.url", Configuration.getDbUri());
			overrideProps.put("jakarta.persistence.jdbc.user", Configuration.getDbUsername());
			overrideProps.put("jakarta.persistence.jdbc.password", Configuration.getDbPassword());

			emf = Persistence.createEntityManagerFactory("movie", overrideProps);
		} catch (Exception e) {
			System.err.println("Error while connecting to database");
			e.printStackTrace();
			System.exit(1);
		} 
	}

	public static EntityManagerFactory getEntityManagerFactory() {
		return emf;
	}

    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
