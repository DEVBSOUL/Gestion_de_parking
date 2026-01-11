package com.examen.parking.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Singleton utility class for managing Hibernate SessionFactory.
 * Provides centralized access to Hibernate session management.
 */
public class HibernateUtil {
    private static SessionFactory sessionFactory;

    // Private constructor to prevent instantiation
    private HibernateUtil() {
    }

    /**
     * Gets the singleton SessionFactory instance.
     * Initializes it on first access using hibernate.cfg.xml configuration.
     * 
     * @return SessionFactory instance
     */
    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            synchronized (HibernateUtil.class) {
                if (sessionFactory == null) {
                    try {
                        // Create SessionFactory from hibernate.cfg.xml
                        Configuration configuration = new Configuration();
                        configuration.configure("hibernate.cfg.xml");
                        sessionFactory = configuration.buildSessionFactory();
                        
                        System.out.println("✅ Hibernate SessionFactory initialized successfully");
                    } catch (Exception e) {
                        System.err.println("❌ Error initializing Hibernate SessionFactory: " + e.getMessage());
                        throw new ExceptionInInitializerError(e);
                    }
                }
            }
        }
        return sessionFactory;
    }

    /**
     * Closes the SessionFactory and releases all resources.
     * Should be called on application shutdown.
     */
    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
            System.out.println("🔒 Hibernate SessionFactory closed");
        }
    }
}
