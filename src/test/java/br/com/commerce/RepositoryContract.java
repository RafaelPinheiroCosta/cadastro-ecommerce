package br.com.commerce;

import br.com.commerce.exception.CampoInvalidoException;
import br.com.commerce.exception.EmailDuplicadoException;
import br.com.commerce.exception.PersistenciaException;
import br.com.commerce.model.Perfil;
import br.com.commerce.model.Usuario;
import br.com.commerce.repository.UsuarioRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

abstract class RepositoryContract {

    abstract UsuarioRepository repository();

    @Test
    void cadastrarEListar() throws PersistenciaException {
        UsuarioRepository repo = repository();
        Usuario ana = new Usuario(" Ana Silva ", " ANA@EXAMPLE.COM ", Perfil.CLIENTE);
        long id = repo.salvar(ana);
        long segundoId = repo.salvar(
                new Usuario("Bruno Lima", "bruno@example.com", Perfil.ADMINISTRADOR));

        assertTrue(id > 0);
        assertEquals(id, ana.getId().longValue());
        assertEquals(2, repo.listarTodos().size());
        Usuario encontrado = repo.listarTodos().get(0);
        assertEquals(id, encontrado.getId().longValue());
        assertEquals("Ana Silva", encontrado.getNome());
        assertEquals("ana@example.com", encontrado.getEmail());
        assertEquals(Perfil.CLIENTE, encontrado.getPerfil());
        assertEquals(segundoId, repo.listarTodos().get(1).getId().longValue());
    }

    @Test
    void rejeitarEmailDuplicado() throws PersistenciaException {
        UsuarioRepository repo = repository();
        repo.salvar(new Usuario("Ana Silva", "ana@example.com", Perfil.CLIENTE));
        assertThrows(EmailDuplicadoException.class, () -> repo.salvar(
                new Usuario("Outro Nome", " ANA@example.com ", Perfil.CLIENTE)));
        assertEquals(1, repo.listarTodos().size());
    }

    @Test
    void rejeitarUsuarioComId() {
        assertThrows(PersistenciaException.class, () -> repository().salvar(
                new Usuario(5L, "Ana Silva", "ana@example.com", Perfil.CLIENTE)));
    }

    @Test
    void listarBancoVazio() throws PersistenciaException {
        assertTrue(repository().listarTodos().isEmpty());
    }

    @Test
    void validarCampos() {
        CampoInvalidoException nome = assertThrows(CampoInvalidoException.class,
                () -> new Usuario("A", "ana@example.com", Perfil.CLIENTE));
        CampoInvalidoException email = assertThrows(CampoInvalidoException.class,
                () -> new Usuario("Ana Silva", "errado", Perfil.CLIENTE));
        CampoInvalidoException perfil = assertThrows(CampoInvalidoException.class,
                () -> new Usuario("Ana Silva", "ana@example.com", null));
        assertEquals("nome", nome.getCampo());
        assertEquals("email", email.getCampo());
        assertEquals("perfil", perfil.getCampo());
    }

    @Test
    @Tag("desafio")
    void atualizarPreservaId() throws PersistenciaException {
        UsuarioRepository repo = repository();
        long id = repo.salvar(new Usuario("Ana Silva", "ana@example.com", Perfil.CLIENTE));
        assertTrue(repo.atualizar(new Usuario(
                id, "Ana Souza", "ana@example.com", Perfil.ADMINISTRADOR)));
        assertEquals(1, repo.listarTodos().size());
        Usuario atualizado = repo.listarTodos().get(0);
        assertEquals(id, atualizado.getId().longValue());
        assertEquals("Ana Souza", atualizado.getNome());
        assertEquals(Perfil.ADMINISTRADOR, atualizado.getPerfil());
    }

    @Test
    @Tag("desafio")
    void rejeitarEmailDuplicadoNaEdicao() throws PersistenciaException {
        UsuarioRepository repo = repository();
        repo.salvar(new Usuario("Ana Silva", "ana@example.com", Perfil.CLIENTE));
        long id = repo.salvar(new Usuario("Bruno Lima", "bruno@example.com", Perfil.CLIENTE));
        assertThrows(EmailDuplicadoException.class, () -> repo.atualizar(
                new Usuario(id, "Bruno Lima", "ana@example.com", Perfil.CLIENTE)));
        assertEquals("bruno@example.com", repo.listarTodos().get(1).getEmail());
    }

    @Test
    @Tag("desafio")
    void excluirEReutilizarEmail() throws PersistenciaException {
        UsuarioRepository repo = repository();
        long id = repo.salvar(new Usuario("Ana Silva", "ana@example.com", Perfil.CLIENTE));
        assertTrue(repo.excluir(id));
        assertFalse(repo.excluir(id));
        assertTrue(repo.listarTodos().isEmpty());
        assertTrue(repo.salvar(new Usuario("Ana Silva", "ana@example.com", Perfil.CLIENTE)) > id);
    }

    @Test
    @Tag("desafio")
    void atualizarOuExcluirIdInexistente() throws PersistenciaException {
        UsuarioRepository repo = repository();
        assertFalse(repo.atualizar(new Usuario(
                999L, "Ana Silva", "ana@example.com", Perfil.CLIENTE)));
        assertFalse(repo.excluir(999));
    }

    @Test
    @Tag("desafio")
    void rejeitarAtualizacaoSemId() {
        assertThrows(PersistenciaException.class, () -> repository().atualizar(
                new Usuario("Ana Silva", "ana@example.com", Perfil.CLIENTE)));
    }
}
