package com.agenda.factory;

import com.agenda.config.DatabaseConnection;
import com.agenda.config.impl.MariaDBConnection;
import com.agenda.repository.IPersonaRepository;
import com.agenda.repository.IDireccionRepository;
import com.agenda.repository.impl.PersonaRepository;
import com.agenda.repository.impl.DireccionRepository;

public class RepositoryFactory {

    private static final String URL = "jdbc:mariadb://localhost:3306/agenda?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "usuario1";
    private static final String PASSWORD = "superpassword";

    private static DatabaseConnection dbConnection;
    private static IDireccionRepository direccionRepository;
    private static IPersonaRepository personaRepository;

    public static synchronized DatabaseConnection getDatabaseConnection() {
        if (dbConnection == null) {
            dbConnection = new MariaDBConnection(URL, USER, PASSWORD);
        }
        return dbConnection;
    }

    public static synchronized IDireccionRepository getDireccionRepository() {
        if (direccionRepository == null) {
            direccionRepository = new DireccionRepository(getDatabaseConnection());
        }
        return direccionRepository;
    }

    public static synchronized IPersonaRepository getPersonaRepository() {
        if (personaRepository == null) {
            personaRepository = new PersonaRepository(
                    getDatabaseConnection(),
                    getDireccionRepository()
            );
        }
        return personaRepository;
    }
}