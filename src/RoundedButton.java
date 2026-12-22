import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * 支持圆角背景、悬停和按下状态的自定义按钮。
 */
final class RoundedButton extends JButton {
    private Color fill;

    /**
     * 创建指定颜色和文字的圆角按钮。
     *
     * @param text 按钮文字
     * @param fill 正常状态的填充色
     * @param foreground 文字颜色
     */
    RoundedButton(String text, Color fill, Color foreground) {
        super(text);
        this.fill = fill;
        setForeground(foreground);
        setBackground(fill);
        setOpaque(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
    }

    /**
     * 动态修改按钮的填充色和文字颜色。
     *
     * @param background 新的背景色
     * @param foreground 新的文字颜色
     */
    void setColors(Color background, Color foreground) {
        fill = background;
        setForeground(foreground);
        repaint();
    }

    /**
     * 根据按钮状态绘制圆角背景和按钮内容。
     *
     * @param graphics 图形绘制上下文
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color color = fill;
        if (getModel().isPressed()) {
            color = color.darker();
        } else if (getModel().isRollover()) {
            color = color.brighter();
        }
        g.setColor(color);
        g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g.dispose();
        super.paintComponent(graphics);
    }
}
