import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 监听账目表格双击操作并执行对应处理。
 */
final class RecordRowMouseListener extends MouseAdapter {
    private final Runnable doubleClickAction;

    /**
     * 创建表格行双击监听器。
     *
     * @param doubleClickAction 双击记录后执行的操作
     */
    RecordRowMouseListener(Runnable doubleClickAction) {
        this.doubleClickAction = doubleClickAction;
    }

    /**
     * 在用户双击表格行时执行预设操作。
     *
     * @param event 鼠标事件
     */
    @Override
    public void mouseClicked(MouseEvent event) {
        if (event.getClickCount() == 2) {
            doubleClickAction.run();
        }
    }
}
