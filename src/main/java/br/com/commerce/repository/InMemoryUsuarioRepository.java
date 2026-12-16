package br.com.commerce.repository;

import br.com.commerce.exception.EmailDuplicadoException;
import br.com.commerce.exception.PersistenciaException;
import br.com.commerce.model.Usuario;
import java.util.ArrayList;
import java.util.List;

public class InMemoryUsuarioRepository implements UsuarioRepository {

    private final List<Usuario> usuarios = new ArrayList<>();
    private long proximoId = 1;

    @Override
    public long salvar(Usuario usuario) throws PersistenciaException {
        if (usuario.getId() != null) {
            throw new PersistenciaException("Usuário já possui ID.");
        }

        verificarEmailDuplicado(usuario);
        usuario.atribuirId(proximoId);
        usuarios.add(copiar(usuario));
        proximoId++;

        return usuario.getId();
    }

    @Override
    public List<Usuario> listarTodos() {
        List<Usuario> resultado = new ArrayList<>();

        for (Usuario usuario : usuarios) {
            resultado.add(copiar(usuario));
        }

        return resultado;
    }

    @Override
    public boolean atualizar(Usuario usuario) throws PersistenciaException {
        if (usuario.getId() == null) {
            throw new PersistenciaException("Informe o ID do usuário.");
        }

        int indice = localizarIndice(usuario.getId());

        if (indice == -1) {
            return false;
        }

        verificarEmailDuplicado(usuario);
        usuarios.set(indice, copiar(usuario));
        return true;
    }

    @Override
    public boolean excluir(long id) {
        int indice = localizarIndice(id);

        if (indice == -1) {
            return false;
        }

        usuarios.remove(indice);
        return true;
    }

    private int localizarIndice(long id) {
        for (int i = 0; i < usuarios.size(); i++) {
            if (usuarios.get(i).getId() == id) {
                return i;
            }
        }

        return -1;
    }

    private void verificarEmailDuplicado(Usuario usuario)
            throws PersistenciaException {

        for (Usuario cadastrado : usuarios) {
            boolean mesmoEmail = cadastrado.getEmail().equals(usuario.getEmail());
            boolean mesmoId = cadastrado.getId().equals(usuario.getId());

            if (mesmoEmail && !mesmoId) {
                throw new EmailDuplicadoException();
            }
        }
    }

    private Usuario copiar(Usuario usuario) {
        return new Usuario(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil()
        );
    }
}
