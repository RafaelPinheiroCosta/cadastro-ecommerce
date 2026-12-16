package br.com.commerce.repository;

import br.com.commerce.exception.PersistenciaException;
import br.com.commerce.model.Usuario;
import java.util.List;

public interface UsuarioRepository {

    long salvar(Usuario usuario) throws PersistenciaException;

    List<Usuario> listarTodos() throws PersistenciaException;

    boolean atualizar(Usuario usuario) throws PersistenciaException;

    boolean excluir(long id) throws PersistenciaException;
}
