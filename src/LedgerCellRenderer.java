import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;

/**
 * 根据账目类型和金额列设置表格单元格的颜色与字体。
 */
final class LedgerCellRenderer extends DefaultTableCellRenderer {
    private final int typeColumn;
    private final int amountColumn;

    /**
     * 创建账目表格单元格渲染器。
     *
     * @param typeColumn 收支类型所在列
     * @param amountColumn 金额所在列
     */
    LedgerCellRenderer(int typeColumn, int amountColumn) {
        this.typeColumn = typeColumn;
        this.amountColumn = amountColumn;
    }

    /**
     * 生成并设置指定单元格的显示组件。
     *
     * @param source 表格组件
     * @param value 单元格值
     * @param selected 单元格是否被选中
     * @param focus 单元格是否拥有焦点
     * @param row 当前行号
     * @param column 当前列号
     * @return 用于显示的标签组件
     */
    @Override
    public Component getTableCellRendererComponent(JTable source, Object value,
            boolean selected, boolean focus, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(
                source, value, selected, focus, row, column);
        label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        label.setFont(FinanceFrame.REGULAR);
        label.setForeground(FinanceFrame.TEXT);
        label.setBackground(selected ? new Color(232, 246, 243) : Color.WHITE);
        if (column == typeColumn) {
            label.setForeground("收入".equals(value) ? FinanceFrame.INCOME : FinanceFrame.EXPENSE);
            label.setFont(FinanceFrame.MEDIUM);
        } else if (column == amountColumn) {
            Object type = source.getValueAt(row, typeColumn);
            label.setForeground("收入".equals(type) ? FinanceFrame.INCOME : FinanceFrame.EXPENSE);
            label.setFont(FinanceFrame.MEDIUM);
        }
        return label;
    }
}
