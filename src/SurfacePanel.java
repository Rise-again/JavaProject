import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/**
 * 绘制白色圆角卡片和浅灰色边框的基础面板。
 */
final class SurfacePanel extends JPanel {
    /**
     * 创建使用指定布局管理器的卡片面板。
     *
     * @param layout 面板布局管理器
     */
    SurfacePanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    /**
     * 绘制面板的白色圆角背景与浅灰色边框。
     *
     * @param graphics 图形绘制上下文
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
        g.setColor(FinanceFrame.BORDER);
        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
        g.dispose();
    }
}
