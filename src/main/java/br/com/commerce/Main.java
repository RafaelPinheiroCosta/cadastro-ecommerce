package br.com.commerce;

import br.com.commerce.config.JpaConfig;
import br.com.commerce.repository.JpaUsuarioRepository;
import jakarta.persistence.EntityManagerFactory;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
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
            EntityManagerFactory factory = JpaConfig.criarFactory();
            UsuarioRepository repository = new JpaUsuarioRepository(factory);

            SwingUtilities.invokeLater(() -> {
                configurarVisual();
                MainFrame tela = new MainFrame(repository);
                tela.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent evento) {
                        factory.close();
                    }
                });
                tela.setVisible(true);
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
