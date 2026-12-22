import javax.swing.table.DefaultTableModel;

/**
 * 禁止用户直接编辑单元格的只读表格模型。
 */
final class ReadOnlyTableModel extends DefaultTableModel {
    /**
     * 创建具有指定列名的只读表格模型。
     *
     * @param columns 列名数组
     */
    ReadOnlyTableModel(String[] columns) {
        super(columns, 0);
    }

    /**
     * 禁止直接编辑任意单元格。
     *
     * @param row 行号
     * @param column 列号
     * @return 始终返回 false
     */
    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}
