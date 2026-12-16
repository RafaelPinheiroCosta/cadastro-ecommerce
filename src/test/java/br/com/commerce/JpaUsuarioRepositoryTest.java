package br.com.commerce;

import br.com.commerce.exception.PersistenciaException;
import br.com.commerce.model.Perfil;
import br.com.commerce.model.Usuario;
import br.com.commerce.repository.JpaUsuarioRepository;
import br.com.commerce.repository.UsuarioRepository;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.Properties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import static org.junit.jupiter.api.Assertions.assertEquals;

@EnabledIfEnvironmentVariable(named = "COMMERCE_TEST_PASSWORD", matches = ".+")
class JpaUsuarioRepositoryTest extends RepositoryContract {

    private EntityManagerFactory factory;
    private Properties propriedades;
    private UsuarioRepository repo;

    @BeforeEach
    void preparar() {
        propriedades = new Properties();
        propriedades.setProperty("jakarta.persistence.jdbc.url",
                "jdbc:mysql://127.0.0.1:3306/commerce_jpa_test");
        propriedades.setProperty("jakarta.persistence.jdbc.user", "commerce_test");
        propriedades.setProperty("jakarta.persistence.jdbc.password",
                System.getenv("COMMERCE_TEST_PASSWORD"));
        propriedades.setProperty("hibernate.hbm2ddl.auto", "update");
        factory = Persistence.createEntityManagerFactory("commerce", propriedades);
        try (EntityManager em = factory.createEntityManager()) {
            EntityTransaction transacao = em.getTransaction();
            transacao.begin();
            em.createQuery("DELETE FROM Usuario").executeUpdate();
            transacao.commit();
        }
        repo = new JpaUsuarioRepository(factory);
    }

    @Override
    UsuarioRepository repository() {
        return repo;
    }

    @AfterEach
    void fechar() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }

    @Test
    void preservaDadosAoReabrirFactory() throws PersistenciaException {
        long id = repo.salvar(new Usuario("Ana Silva", "ana@example.com", Perfil.CLIENTE));
        factory.close();
        factory = Persistence.createEntityManagerFactory("commerce", propriedades);
        UsuarioRepository novoRepo = new JpaUsuarioRepository(factory);
        assertEquals(id, novoRepo.listarTodos().get(0).getId().longValue());
    }
}
