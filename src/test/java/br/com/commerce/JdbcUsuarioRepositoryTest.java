package br.com.commerce;

import br.com.commerce.config.DatabaseConfig;
import br.com.commerce.exception.PersistenciaException;
import br.com.commerce.model.Perfil;
import br.com.commerce.model.Usuario;
import br.com.commerce.repository.JdbcUsuarioRepository;
import br.com.commerce.repository.UsuarioRepository;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.Properties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@EnabledIfEnvironmentVariable(named = "COMMERCE_TEST_PASSWORD", matches = ".+")
class JdbcUsuarioRepositoryTest extends RepositoryContract {

    private DatabaseConfig database;
    private UsuarioRepository repo;

    @BeforeEach
    void preparar() throws SQLException {
        Properties propriedades = new Properties();
        propriedades.setProperty("db.url", "jdbc:mysql://127.0.0.1:3306/commerce_jdbc_test");
        propriedades.setProperty("db.username", "commerce_test");
        propriedades.setProperty("db.password", System.getenv("COMMERCE_TEST_PASSWORD"));
        database = new DatabaseConfig(propriedades);
        try (Connection conn = database.conectar();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM usuarios");
        }
        repo = new JdbcUsuarioRepository(database);
    }

    @Override
    UsuarioRepository repository() {
        return repo;
    }

    @Test
    void preservaDadosAoReconectar() throws PersistenciaException {
        long id = repo.salvar(new Usuario("Ana Silva", "ana@example.com", Perfil.CLIENTE));
        UsuarioRepository novoRepo = new JdbcUsuarioRepository(database);
        assertEquals(id, novoRepo.listarTodos().get(0).getId().longValue());
    }

    @Test
    void falhaDeConexaoTemExcecaoPersonalizada() {
        Properties propriedades = new Properties();
        propriedades.setProperty("db.url", "jdbc:invalido:teste");
        UsuarioRepository invalido = new JdbcUsuarioRepository(
                new DatabaseConfig(propriedades));
        assertThrows(PersistenciaException.class, invalido::listarTodos);
    }
}
