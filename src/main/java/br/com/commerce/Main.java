package br.com.commerce;

import br.com.commerce.config.DatabaseConfig;
import br.com.commerce.repository.JdbcUsuarioRepository;
import br.com.commerce.repository.UsuarioRepository;
import br.com.commerce.view.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class Main {

    public static void main(String[] args) {

        DatabaseConfig database = new DatabaseConfig();

        UsuarioRepository repository = new JdbcUsuarioRepository(database);

        SwingUtilities.invokeLater(() -> {
            configurarVisual();
            new MainFrame(repository).setVisible(true);
        });
    }

    private static void configurarVisual() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            System.err.println("Utilizando o visual padrão do Swing.");
        }
    }
}
