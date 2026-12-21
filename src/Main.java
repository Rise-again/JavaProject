import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Keep Swing's built-in look and feel when the system theme is unavailable.
        }

        SwingUtilities.invokeLater(() -> {
            try {
                LedgerManager manager = new LedgerManager();
                new FinanceFrame(manager).showWindow();
            } catch (IOException exception) {
                JOptionPane.showMessageDialog(null,
                        "无法读取账本文件。\n" + exception.getMessage(),
                        "启动失败", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
