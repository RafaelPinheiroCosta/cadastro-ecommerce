package br.com.commerce.config;

import br.com.commerce.exception.PersistenciaException;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceException;

public class JpaConfig {

    public static EntityManagerFactory criarFactory()
            throws PersistenciaException {

        try {
            return Persistence.createEntityManagerFactory("commerce");

        } catch (PersistenceException e) {
            throw new PersistenciaException(
                    "Erro ao inicializar o banco de dados.", e);
        }
    }
}
