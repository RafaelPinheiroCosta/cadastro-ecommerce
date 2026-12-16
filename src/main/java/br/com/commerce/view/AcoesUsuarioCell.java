package br.com.commerce.view;

import br.com.commerce.model.Usuario;
import javax.swing.AbstractCellEditor;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;

class AcoesUsuarioCell extends AbstractCellEditor
        implements TableCellRenderer, TableCellEditor {

    private final JPanel visualizacao;
    private final JPanel edicao;
    private Usuario usuario;

    AcoesUsuarioCell(MainFrame tela) {
        visualizacao = criarPainel(criarEditar(), criarExcluir());

        JButton botaoEditar = criarEditar();
        JButton botaoExcluir = criarExcluir();
        edicao = criarPainel(botaoEditar, botaoExcluir);

        botaoEditar.addActionListener(evento -> {
            Usuario selecionado = usuario;
            fireEditingStopped();
            tela.iniciarEdicao(selecionado);
        });
        botaoExcluir.addActionListener(evento -> {
            Usuario selecionado = usuario;
            fireEditingStopped();
            tela.confirmarExclusao(selecionado);
        });
    }

    private JPanel criarPainel(JButton editar, JButton excluir) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 5));
        painel.add(editar);
        painel.add(excluir);
        return painel;
    }

    private JButton criarEditar() {
        JButton botao = new JButton("Editar");
        botao.setForeground(new Color(30, 75, 135));
        return botao;
    }

    private JButton criarExcluir() {
        JButton botao = new JButton("Excluir");
        botao.setForeground(new Color(165, 40, 40));
        return botao;
    }

    @Override
    public Component getTableCellRendererComponent(
            JTable tabela, Object valor, boolean selecionado,
            boolean foco, int linha, int coluna) {
        visualizacao.setBackground(selecionado
                ? tabela.getSelectionBackground() : tabela.getBackground());
        return visualizacao;
    }

    @Override
    public Component getTableCellEditorComponent(
            JTable tabela, Object valor, boolean selecionado,
            int linha, int coluna) {
        usuario = (Usuario) valor;
        edicao.setBackground(tabela.getSelectionBackground());
        return edicao;
    }

    @Override
    public Object getCellEditorValue() {
        return usuario;
    }
}
