package br.com.commerce.config;

import br.com.commerce.exception.PersistenciaException;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class JpaConfig {

    public static EntityManagerFactory criarFactory() throws PersistenciaException {
        Properties propriedades = new Properties();

        try (InputStream arquivo = JpaConfig.class
                .getResourceAsStream("/application.properties")) {

            if (arquivo == null) {
                throw new PersistenciaException("application.properties não encontrado.");
            }

            propriedades.load(arquivo);
            String senha = System.getenv("COMMERCE_DB_PASSWORD");

            if (senha != null) {
                propriedades.setProperty("jakarta.persistence.jdbc.password", senha);
            }

            return Persistence.createEntityManagerFactory("commerce", propriedades);

        } catch (IOException | PersistenceException e) {
            throw new PersistenciaException("Erro ao inicializar o banco de dados.", e);
        }
    }
}
