package br.com.commerce;

import br.com.commerce.repository.InMemoryUsuarioRepository;
import br.com.commerce.repository.UsuarioRepository;
import br.com.commerce.view.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class Main {

    public static void main(String[] args) {
        UsuarioRepository repository = new InMemoryUsuarioRepository();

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
