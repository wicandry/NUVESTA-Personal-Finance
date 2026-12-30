package app;

import javax.swing.SwingUtilities;
import service.TransactionService;
import view.MainFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TransactionService service = new TransactionService();
            new MainFrame(service).setVisible(true);
        });
    }
}
