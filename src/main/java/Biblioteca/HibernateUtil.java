package Biblioteca;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

public class HibernateUtil {
    private static final SessionFactory sessionFactory;
    private static Session session;

    static {
        try {
            StandardServiceRegistry ssr = new StandardServiceRegistryBuilder()
                    //.configure("hibernate.cfg.xml")
                     .configure("hibernate.cfg.xml") // XML 
                    .build();

            Metadata meta = new MetadataSources(ssr).getMetadataBuilder().build();

            sessionFactory = meta.getSessionFactoryBuilder().build();
            session = sessionFactory.openSession();
        } catch (HibernateException ex) {
            System.err.println("Error al crear la conf de hibernate: " + ex.getMessage());
            throw new ExceptionInInitializerError();
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void openSession() {
        try {
            session = sessionFactory.openSession();
        } catch (HibernateException ex) {
            System.err.println("Error al abrir una sesión de hibernate: " + ex.getMessage());
            throw new ExceptionInInitializerError();
        }
    }

    public static Session getCurrentSession() {
        if ((session == null) || (!session.isOpen())) {
            openSession();
        }
        return session;
    }

    public static void closeSession() {
        if (session != null) {
            session.close();
        }

        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}