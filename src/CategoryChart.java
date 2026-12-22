import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 按支出类别汇总金额并绘制横向排行图。
 */
final class CategoryChart extends JPanel {
    private List<LedgerEntry> entries = Collections.emptyList();

    /**
     * 创建支出分类图表组件。
     */
    CategoryChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(320, 185));
    }

    /**
     * 设置参与统计的账目并请求重绘图表。
     *
     * @param entries 账目数据
     */
    void setEntries(List<LedgerEntry> entries) {
        this.entries = new ArrayList<>(entries);
        repaint();
    }

    /**
     * 汇总并按金额降序绘制最多五个支出类别。
     *
     * @param graphics 图形绘制上下文
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Map<String, BigDecimal> totals = new HashMap<>();
        for (LedgerEntry entry : entries) {
            if ("支出".equals(entry.getType())) {
                totals.put(entry.getCategory(), totals.getOrDefault(entry.getCategory(), BigDecimal.ZERO)
                        .add(entry.getAmount()));
            }
        }
        List<Map.Entry<String, BigDecimal>> categories = new ArrayList<>(totals.entrySet());
        categories.sort(Map.Entry.<String, BigDecimal>comparingByValue().reversed());
        if (categories.isEmpty()) {
            g.setFont(FinanceFrame.REGULAR);
            g.setColor(FinanceFrame.MUTED);
            g.drawString("暂无支出记录", 12, Math.max(35, getHeight() / 2));
            g.dispose();
            return;
        }

        int count = Math.min(5, categories.size());
        int rowHeight = Math.max(30, (getHeight() - 8) / count);
        int labelWidth = 69;
        int valueWidth = 65;
        int barX = labelWidth + 4;
        int barWidth = Math.max(40, getWidth() - barX - valueWidth - 8);
        double max = categories.get(0).getValue().doubleValue();
        Color[] colors = {
                new Color(86, 167, 225),
                new Color(90, 190, 164),
                new Color(240, 172, 98),
                new Color(167, 137, 221),
                new Color(228, 122, 141)
        };

        g.setFont(FinanceFrame.SMALL);
        for (int i = 0; i < count; i++) {
            Map.Entry<String, BigDecimal> item = categories.get(i);
            int y = 8 + i * rowHeight;
            g.setColor(FinanceFrame.TEXT);
            String name = item.getKey();
            if (name.length() > 5) {
                name = name.substring(0, 5) + "…";
            }
            g.drawString(name, 2, y + 16);
            g.setColor(new Color(240, 243, 247));
            g.fillRoundRect(barX, y + 5, barWidth, 13, 8, 8);
            g.setColor(colors[i % colors.length]);
            int fillWidth = Math.max(5, (int) (barWidth * item.getValue().doubleValue() / max));
            g.fillRoundRect(barX, y + 5, fillWidth, 13, 8, 8);
            g.setColor(FinanceFrame.MUTED);
            String value = compactMoney(item.getValue());
            int valueX = getWidth() - valueWidth + 2;
            g.drawString(value, valueX, y + 16);
        }
        g.dispose();
    }

    /**
     * 将分类金额格式化为简短的人民币文字。
     *
     * @param amount 分类金额
     * @return 格式化后的金额文字
     */
    private String compactMoney(BigDecimal amount) {
        double value = amount.doubleValue();
        if (value >= 10000) {
            return String.format(Locale.US, "¥%.1f万", value / 10000);
        }
        return String.format(Locale.US, "¥%.0f", value);
    }
}
