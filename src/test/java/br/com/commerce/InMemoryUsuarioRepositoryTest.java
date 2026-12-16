package br.com.commerce;

import br.com.commerce.exception.PersistenciaException;
import br.com.commerce.model.Perfil;
import br.com.commerce.model.Usuario;
import br.com.commerce.repository.InMemoryUsuarioRepository;
import br.com.commerce.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryUsuarioRepositoryTest extends RepositoryContract {

    private final UsuarioRepository repo = new InMemoryUsuarioRepository();

    @Override
    UsuarioRepository repository() {
        return repo;
    }

    @Test
    void novaInstanciaNaoPreservaDados() throws PersistenciaException {
        repo.salvar(new Usuario("Ana Silva", "ana@example.com", Perfil.CLIENTE));
        assertTrue(new InMemoryUsuarioRepository().listarTodos().isEmpty());
    }

    @Test
    void alteracaoExternaNaoModificaColecao() throws PersistenciaException {
        repo.salvar(new Usuario("Ana Silva", "ana@example.com", Perfil.CLIENTE));
        Usuario usuario = repo.listarTodos().get(0);
        usuario.alterarDados("Ana Souza", "nova@example.com", Perfil.CLIENTE);
        assertEquals("Ana Silva", repo.listarTodos().get(0).getNome());
    }
}
