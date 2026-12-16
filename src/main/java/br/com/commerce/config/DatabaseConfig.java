package br.com.commerce.config;

import br.com.commerce.exception.PersistenciaException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConfig {

    private final Properties propriedades;

    public DatabaseConfig(Properties propriedades) {
        this.propriedades = propriedades;
    }

    public static DatabaseConfig carregar() throws PersistenciaException {
        Properties propriedades = new Properties();

        try (InputStream arquivo = DatabaseConfig.class
                .getResourceAsStream("/application.properties")) {

            if (arquivo == null) {
                throw new PersistenciaException("application.properties não encontrado.");
            }

            propriedades.load(arquivo);
            String senha = System.getenv("COMMERCE_DB_PASSWORD");

            if (senha != null) {
                propriedades.setProperty("db.password", senha);
            }

            return new DatabaseConfig(propriedades);

        } catch (IOException e) {
            throw new PersistenciaException("Erro ao carregar configurações.", e);
        }
    }

    public Connection conectar() throws SQLException {
        return DriverManager.getConnection(
                propriedades.getProperty("db.url"),
                propriedades.getProperty("db.username"),
                propriedades.getProperty("db.password")
        );
    }
}
