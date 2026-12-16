package br.com.commerce.view;

import br.com.commerce.model.Perfil;
import br.com.commerce.model.Usuario;
import br.com.commerce.exception.CampoInvalidoException;
import br.com.commerce.exception.EmailDuplicadoException;
import br.com.commerce.exception.PersistenciaException;
import br.com.commerce.repository.UsuarioRepository;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableColumn;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

public class MainFrame extends JFrame {

    private static final Color AZUL = new Color(24, 39, 60);
    private static final Color VERDE = new Color(20, 110, 70);
    private static final Color VERMELHO = new Color(165, 40, 40);

    private final UsuarioRepository repository;
    private final JTextField nome = new JTextField(24);
    private final JTextField email = new JTextField(24);
    private final JComboBox<Perfil> perfil = new JComboBox<>(Perfil.values());
    private final JButton salvar = new JButton("Salvar");
    private final JButton cancelar = new JButton("Limpar");
    private final JLabel tituloFormulario = new JLabel("Cadastrar usuário");
    private final JLabel erroNome = new JLabel(" ");
    private final JLabel erroEmail = new JLabel(" ");
    private final JLabel erroPerfil = new JLabel(" ");
    private final JLabel mensagem = new JLabel(" ");
    private final JLabel total = new JLabel("0 registros");
    private final UsuarioTableModel modelo = new UsuarioTableModel();
    private final JTable tabela = new JTable(modelo);
    private Long idEdicao;

    public MainFrame(UsuarioRepository repository) {
        super("Commerce | Identity");
        this.repository = repository;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(790, 540));
        setSize(1000, 650);
        setLocationRelativeTo(null);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(criarCabecalho(), BorderLayout.NORTH);
        raiz.add(criarConteudo(), BorderLayout.CENTER);
        setContentPane(raiz);

        salvar.addActionListener(evento -> salvarUsuario());
        cancelar.addActionListener(evento -> {
            limparFormulario();
            mensagem.setText(" ");
        });

        getRootPane().setDefaultButton(salvar);
        limparFormulario();
        carregarUsuarios();
    }

    private JPanel criarCabecalho() {
        JPanel painel = new JPanel(new BorderLayout(0, 5));
        painel.setBackground(AZUL);
        painel.setBorder(new EmptyBorder(17, 24, 17, 24));

        JLabel titulo = new JLabel("COMMERCE  /  Identity");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 23f));

        JLabel subtitulo = new JLabel("Gestão de usuários");
        subtitulo.setForeground(new Color(205, 219, 235));

        painel.add(titulo, BorderLayout.NORTH);
        painel.add(subtitulo, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarConteudo() {
        JPanel painel = new JPanel(new BorderLayout(0, 20));
        painel.setBackground(Color.WHITE);
        painel.setBorder(new EmptyBorder(20, 24, 20, 24));
        painel.add(criarFormulario(), BorderLayout.NORTH);
        painel.add(criarTabela(), BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarFormulario() {
        JPanel painel = new JPanel(new BorderLayout(0, 12));
        painel.setOpaque(false);
        tituloFormulario.setFont(
                tituloFormulario.getFont().deriveFont(Font.BOLD, 19f));
        painel.add(tituloFormulario, BorderLayout.NORTH);

        JPanel campos = new JPanel(new GridLayout(1, 3, 16, 0));
        campos.setOpaque(false);
        campos.add(criarCampo("Nome completo", nome, erroNome));
        campos.add(criarCampo("E-mail", email, erroEmail));
        campos.add(criarCampo("Perfil de acesso", perfil, erroPerfil));
        painel.add(campos, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout(0, 6));
        rodape.setOpaque(false);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botoes.setOpaque(false);
        botoes.add(salvar);
        botoes.add(cancelar);
        rodape.add(botoes, BorderLayout.NORTH);
        rodape.add(mensagem, BorderLayout.SOUTH);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarCampo(
            String rotulo, Component campo, JLabel erro) {
        JPanel painel = new JPanel(new BorderLayout(0, 5));
        painel.setOpaque(false);
        painel.add(new JLabel(rotulo), BorderLayout.NORTH);
        painel.add(campo, BorderLayout.CENTER);
        erro.setForeground(VERMELHO);
        painel.add(erro, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarTabela() {
        JPanel painel = new JPanel(new BorderLayout(0, 8));
        painel.setOpaque(false);
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        JLabel titulo = new JLabel("Usuários cadastrados");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        JButton atualizar = new JButton("Atualizar lista");
        atualizar.addActionListener(evento -> carregarUsuarios());
        cabecalho.add(titulo, BorderLayout.WEST);
        cabecalho.add(atualizar, BorderLayout.EAST);
        painel.add(cabecalho, BorderLayout.NORTH);

        tabela.setRowHeight(40);
        tabela.setFillsViewportHeight(true);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        configurarColunas();
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        painel.add(total, BorderLayout.SOUTH);
        return painel;
    }

    private void configurarColunas() {
        int[] larguras = {50, 180, 260, 135, 185};

        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }

        TableColumn acoes = tabela.getColumnModel().getColumn(
                UsuarioTableModel.COLUNA_ACOES);
        acoes.setMinWidth(180);
        AcoesUsuarioCell celula = new AcoesUsuarioCell(this);
        acoes.setCellRenderer(celula);
        acoes.setCellEditor(celula);
    }

    private void salvarUsuario() {
        limparErros();

        try {
            Usuario usuario = new Usuario(
                    idEdicao, nome.getText(), email.getText(),
                    (Perfil) perfil.getSelectedItem());

            String sucesso;

            if (idEdicao == null) {
                long id = repository.salvar(usuario);
                sucesso = "Usuário cadastrado com sucesso! ID: " + id;
            } else {
                if (!repository.atualizar(usuario)) {
                    tratarRegistroAusente();
                    return;
                }

                sucesso = "Usuário atualizado com sucesso!";
            }

            limparFormulario();
            if (carregarUsuarios()) {
                mostrarMensagem(sucesso, false);
            }
        } catch (CampoInvalidoException e) {
            mostrarErroCampo(e.getCampo(), e.getMessage());
        } catch (EmailDuplicadoException e) {
            mostrarErroCampo("email", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarFalha(e);
        }
    }

    void iniciarEdicao(Usuario usuario) {
        limparErros();
        idEdicao = usuario.getId();
        nome.setText(usuario.getNome());
        email.setText(usuario.getEmail());
        perfil.setSelectedItem(usuario.getPerfil());
        tituloFormulario.setText("Editar usuário — ID " + idEdicao);
        salvar.setText("Editar");
        cancelar.setText("Cancelar edição");
        mensagem.setText(" ");
        nome.requestFocusInWindow();
    }

    void confirmarExclusao(Usuario usuario) {
        int resposta = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza de que deseja excluir " + usuario.getNome() + "?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (!repository.excluir(usuario.getId())) {
                tratarRegistroAusente();
                return;
            }

            if (usuario.getId().equals(idEdicao)) {
                limparFormulario();
            }

            if (carregarUsuarios()) {
                mostrarMensagem("Usuário excluído com sucesso!", false);
            }
        } catch (PersistenciaException e) {
            mostrarFalha(e);
        }
    }

    private void tratarRegistroAusente() {
        limparFormulario();
        if (carregarUsuarios()) {
            mostrarMensagem("Usuário não encontrado.", true);
        }
    }

    private boolean carregarUsuarios() {
        try {
            if (tabela.isEditing()) {
                tabela.getCellEditor().cancelCellEditing();
            }

            modelo.atualizar(repository.listarTodos());
            total.setText(modelo.getRowCount() + " registro(s)");
            return true;
        } catch (PersistenciaException e) {
            mostrarFalha(e);
            return false;
        }
    }

    private void limparFormulario() {
        limparErros();
        idEdicao = null;
        nome.setText("");
        email.setText("");
        perfil.setSelectedItem(Perfil.CLIENTE);
        tituloFormulario.setText("Cadastrar usuário");
        salvar.setText("Salvar");
        cancelar.setText("Limpar");
        nome.requestFocusInWindow();
    }

    private void mostrarMensagem(String texto, boolean erro) {
        mensagem.setForeground(erro ? VERMELHO : VERDE);
        mensagem.setText(texto);
    }

    private void limparErros() {
        erroNome.setText(" ");
        erroEmail.setText(" ");
        erroPerfil.setText(" ");
        mensagem.setText(" ");
    }

    private void mostrarErroCampo(String campo, String texto) {
        switch (campo) {
            case "nome":
                erroNome.setText(texto);
                nome.requestFocusInWindow();
                break;
            case "email":
                erroEmail.setText(texto);
                email.requestFocusInWindow();
                break;
            case "perfil":
                erroPerfil.setText(texto);
                perfil.requestFocusInWindow();
                break;
            default:
                mostrarMensagem(texto, true);
        }
    }

    private void mostrarFalha(PersistenciaException e) {
        mostrarMensagem(e.getMessage(), true);

        if (e.getCause() != null) {
            e.printStackTrace();
        }
    }
}
