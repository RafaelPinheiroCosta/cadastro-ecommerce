package br.com.commerce.view;

import br.com.commerce.model.Usuario;
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

class UsuarioTableModel extends AbstractTableModel {

    static final int COLUNA_ACOES = 4;
    private final String[] colunas = {"ID", "Nome", "E-mail", "Perfil", "Ações"};
    private final List<Usuario> usuarios = new ArrayList<>();

    void atualizar(List<Usuario> registros) {
        usuarios.clear();
        usuarios.addAll(registros);
        fireTableDataChanged();
    }

    Usuario getUsuario(int linha) {
        return usuarios.get(linha);
    }

    @Override
    public int getRowCount() {
        return usuarios.size();
    }

    @Override
    public int getColumnCount() {
        return colunas.length;
    }

    @Override
    public String getColumnName(int coluna) {
        return colunas[coluna];
    }

    @Override
    public Class<?> getColumnClass(int coluna) {
        if (coluna == 0) {
            return Long.class;
        }

        if (coluna == COLUNA_ACOES) {
            return Usuario.class;
        }

        return String.class;
    }

    @Override
    public boolean isCellEditable(int linha, int coluna) {
        return coluna == COLUNA_ACOES;
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        Usuario usuario = getUsuario(linha);

        switch (coluna) {
            case 0:
                return usuario.getId();
            case 1:
                return usuario.getNome();
            case 2:
                return usuario.getEmail();
            case 3:
                return usuario.getPerfil().name();
            case COLUNA_ACOES:
                return usuario;
            default:
                throw new IllegalArgumentException("Coluna inválida.");
        }
    }
}
