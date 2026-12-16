package br.com.commerce.repository;

import br.com.commerce.exception.EmailDuplicadoException;
import br.com.commerce.exception.PersistenciaException;
import br.com.commerce.model.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import java.util.List;

public class JpaUsuarioRepository implements UsuarioRepository {

    private final EntityManagerFactory factory;

    public JpaUsuarioRepository(EntityManagerFactory factory) {
        this.factory = factory;
    }

    @Override
    public long salvar(Usuario usuario) throws PersistenciaException {

        if (usuario.getId() != null) {
            throw new PersistenciaException("Usuário já possui ID.");
        }

        verificarEmailDuplicado(usuario);

        try (EntityManager em = factory.createEntityManager()) {

            EntityTransaction transacao = em.getTransaction();

            try {
                transacao.begin();
                em.persist(usuario);
                transacao.commit();

                return usuario.getId();

            } catch (PersistenceException e) {
                if (transacao.isActive()) {
                    transacao.rollback();
                }

                throw e;
            }

        } catch (PersistenceException e) {
            throw new PersistenciaException("Não foi possível cadastrar o usuário.", e);
        }
    }

    @Override
    public List<Usuario> listarTodos() throws PersistenciaException {
        try (EntityManager em = factory.createEntityManager()) {
            return em.createQuery(
                    "SELECT u FROM Usuario u ORDER BY u.id",
                    Usuario.class
            ).getResultList();

        } catch (PersistenceException e) {
            throw new PersistenciaException("Não foi possível listar os usuários.", e);
        }
    }

    @Override
    public boolean atualizar(Usuario usuario) throws PersistenciaException {
        // TODO: implementar a atualização no desafio.
        throw new PersistenciaException("Desafio: implemente a atualização do usuário.");
    }

    @Override
    public boolean excluir(long id) throws PersistenciaException {
        // TODO: implementar a exclusão no desafio.
        throw new PersistenciaException("Desafio: implemente a exclusão do usuário.");
    }

    private void verificarEmailDuplicado(Usuario usuario)
            throws PersistenciaException {

        for (Usuario cadastrado : listarTodos()) {
            boolean mesmoEmail = cadastrado.getEmail().equals(usuario.getEmail());
            boolean mesmoId = cadastrado.getId().equals(usuario.getId());

            if (mesmoEmail && !mesmoId) {
                throw new EmailDuplicadoException();
            }
        }
    }
}
