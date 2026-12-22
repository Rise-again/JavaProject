import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.IOException;

/**
 * 个人记账管理系统的程序启动入口。
 */
public class Main {
    /**
     * 启动个人记账管理系统，并在事件分发线程中创建主窗口。
     *
     * @param args 命令行参数，本程序不使用该参数
     */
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
