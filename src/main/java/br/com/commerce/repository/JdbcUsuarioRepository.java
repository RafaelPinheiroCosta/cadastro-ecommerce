package br.com.commerce.repository;

import br.com.commerce.config.DatabaseConfig;
import br.com.commerce.exception.EmailDuplicadoException;
import br.com.commerce.exception.PersistenciaException;
import br.com.commerce.model.Perfil;
import br.com.commerce.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcUsuarioRepository implements UsuarioRepository {

    private final DatabaseConfig database;

    public JdbcUsuarioRepository(DatabaseConfig database) {
        this.database = database;
    }

    @Override
    public long salvar(Usuario usuario) throws PersistenciaException {
        if (usuario.getId() != null) {
            throw new PersistenciaException("Usuário já possui ID.");
        }

        verificarEmailDuplicado(usuario);

        String sql = """
                INSERT INTO usuarios (nome, email, perfil)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = database.conectar();
             PreparedStatement stmt = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            preencherParametros(stmt, usuario);
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    usuario.atribuirId(rs.getLong(1));
                    return usuario.getId();
                }
            }

            throw new PersistenciaException("Identificador não retornado.");

        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível cadastrar o usuário.", e);
        }
    }

    @Override
    public List<Usuario> listarTodos() throws PersistenciaException {
        String sql = "SELECT id, nome, email, perfil FROM usuarios ORDER BY id";
        List<Usuario> usuarios = new ArrayList<>();

        try (Connection conn = database.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Usuario usuario = new Usuario(
                        rs.getLong("id"),
                        rs.getString("nome"),
                        rs.getString("email"),
                        Perfil.valueOf(rs.getString("perfil"))
                );

                usuarios.add(usuario);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível listar os usuários.", e);
        }

        return usuarios;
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

    private void preencherParametros(PreparedStatement stmt, Usuario usuario)
            throws SQLException {

        stmt.setString(1, usuario.getNome());
        stmt.setString(2, usuario.getEmail());
        stmt.setString(3, usuario.getPerfil().name());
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
