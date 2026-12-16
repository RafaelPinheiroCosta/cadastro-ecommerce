package br.com.commerce;

import br.com.commerce.config.DatabaseConfig;
import br.com.commerce.repository.JdbcUsuarioRepository;
import br.com.commerce.exception.PersistenciaException;
import javax.swing.JOptionPane;
import br.com.commerce.repository.UsuarioRepository;
import br.com.commerce.view.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class Main {

    public static void main(String[] args) {
        try {

            DatabaseConfig database = DatabaseConfig.carregar();

            UsuarioRepository repository = new JdbcUsuarioRepository(database);

            SwingUtilities.invokeLater(() -> {
                configurarVisual();
                new MainFrame(repository).setVisible(true);
            });

        } catch (PersistenciaException e) {
            mostrarFalha(e);
        }
    }

    private static void mostrarFalha(PersistenciaException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null, e.getMessage(),
                "Erro de persistência", JOptionPane.ERROR_MESSAGE);
    }

    private static void configurarVisual() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            System.err.println("Utilizando o visual padrão do Swing.");
        }
    }
}
