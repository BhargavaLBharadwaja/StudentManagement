package com.demo1.StudentManagement.util;


import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Singleton utility that builds and holds the Hibernate SessionFactory.
 * The SessionFactory is thread-safe and expensive to create — create once, reuse always.
 */
public class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY;

    static {
        try {
            // Reads hibernate.cfg.xml from the classpath automatically
            SESSION_FACTORY = new Configuration()
                    .configure("hibernate.cfg.xml")
                    .buildSessionFactory();
        } catch (Exception e) {
            System.err.println("❌  Failed to create SessionFactory: " + e.getMessage());
            throw new ExceptionInInitializerError(e);
        }
    }

    /** Returns the application-wide SessionFactory. */
    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    /** Call once on application shutdown to release JDBC connections. */
    public static void shutdown() {
        if (SESSION_FACTORY != null && !SESSION_FACTORY.isClosed()) {
            SESSION_FACTORY.close();
        }
    }
}