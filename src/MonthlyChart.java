import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 绘制最近六个月收入和支出情况的分组柱状图。
 */
final class MonthlyChart extends JPanel {
    private List<LedgerEntry> entries = Collections.emptyList();

    /**
     * 创建月度收支图表组件。
     */
    MonthlyChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(420, 185));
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
     * 汇总最近六个月数据，并绘制网格线、刻度、图例和收支柱体。
     *
     * @param graphics 图形绘制上下文
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int left = 43;
        int right = 10;
        int top = 13;
        int bottom = 28;
        int chartWidth = Math.max(1, getWidth() - left - right);
        int chartHeight = Math.max(1, getHeight() - top - bottom);

        List<YearMonth> months = new ArrayList<>();
        YearMonth current = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            months.add(current.minusMonths(i));
        }
        Map<YearMonth, BigDecimal[]> totals = new HashMap<>();
        for (YearMonth month : months) {
            totals.put(month, new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
        }
        for (LedgerEntry entry : entries) {
            YearMonth month = YearMonth.from(entry.getDate());
            BigDecimal[] values = totals.get(month);
            if (values != null) {
                int index = "收入".equals(entry.getType()) ? 0 : 1;
                values[index] = values[index].add(entry.getAmount());
            }
        }

        double max = 1;
        boolean hasData = false;
        for (BigDecimal[] values : totals.values()) {
            max = Math.max(max, Math.max(values[0].doubleValue(), values[1].doubleValue()));
            hasData |= values[0].signum() > 0 || values[1].signum() > 0;
        }
        g.setFont(FinanceFrame.SMALL);
        for (int line = 0; line <= 3; line++) {
            int y = top + chartHeight * line / 3;
            g.setColor(new Color(237, 240, 245));
            g.drawLine(left, y, left + chartWidth, y);
            g.setColor(FinanceFrame.MUTED);
            String label = hasData ? compactAmount(max * (3 - line) / 3.0) : "0";
            g.drawString(label, 1, y + 4);
        }
        if (!hasData) {
            g.setColor(FinanceFrame.MUTED);
            String empty = "新增记录后显示趋势";
            int emptyWidth = g.getFontMetrics().stringWidth(empty);
            g.drawString(empty, left + (chartWidth - emptyWidth) / 2, top + chartHeight / 2);
            g.dispose();
            return;
        }

        int groupWidth = chartWidth / months.size();
        int barWidth = Math.max(7, Math.min(18, groupWidth / 4));
        for (int i = 0; i < months.size(); i++) {
            BigDecimal[] values = totals.get(months.get(i));
            int center = left + groupWidth * i + groupWidth / 2;
            int incomeHeight = (int) (chartHeight * values[0].doubleValue() / max);
            int expenseHeight = (int) (chartHeight * values[1].doubleValue() / max);
            g.setColor(FinanceFrame.INCOME);
            g.fillRoundRect(center - barWidth - 2, top + chartHeight - incomeHeight,
                    barWidth, Math.max(2, incomeHeight), 7, 7);
            g.setColor(FinanceFrame.EXPENSE);
            g.fillRoundRect(center + 2, top + chartHeight - expenseHeight,
                    barWidth, Math.max(2, expenseHeight), 7, 7);
            g.setColor(FinanceFrame.MUTED);
            String monthLabel = String.format(Locale.ROOT, "%02d月", months.get(i).getMonthValue());
            int labelWidth = g.getFontMetrics().stringWidth(monthLabel);
            g.drawString(monthLabel, center - labelWidth / 2, getHeight() - 5);
        }
        g.dispose();
    }

    /**
     * 将纵轴金额转换为紧凑文字。
     *
     * @param value 待格式化金额
     * @return 带“万”“千”或普通数字的刻度文字
     */
    private String compactAmount(double value) {
        if (value >= 10000) {
            return String.format(Locale.US, "%.0f万", value / 10000);
        }
        if (value >= 1000) {
            return String.format(Locale.US, "%.1f千", value / 1000);
        }
        return String.format(Locale.US, "%.0f", value);
    }
}
