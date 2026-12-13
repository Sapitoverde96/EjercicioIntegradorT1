package com.cesur.valciro.data.config;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.util.Properties;

/**
 * Proporciona una única fábrica de sesiones Hibernate.
 */
public class SessionFactoryProvider {

    private static final SessionFactory sessionFactory =
            buildSessionFactory();

    private SessionFactoryProvider() {
    }

    private static SessionFactory buildSessionFactory() {

        Properties properties =
                DatasourceFactory.loadProperties();

        String url = DatasourceFactory.setting(
                "db.url",
                "DB_URL",
                properties,
                DatasourceFactory.DEFAULT_URL
        );

        String username = DatasourceFactory.setting(
                "db.username",
                "DB_USER",
                properties,
                null
        );

        String password = DatasourceFactory.setting(
                "db.password",
                "DB_PSWD",
                properties,
                null
        );

        return new Configuration()
                .configure()
                .setProperty(
                        "hibernate.connection.url", url)
                .setProperty(
                        "hibernate.connection.username", username)
                .setProperty(
                        "hibernate.connection.password", password)
                .buildSessionFactory();
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}