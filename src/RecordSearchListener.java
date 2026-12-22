import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * 监听搜索输入框变化并在内容改变时执行刷新操作。
 */
final class RecordSearchListener implements DocumentListener {
    private final Runnable refreshAction;

    /**
     * 创建搜索输入监听器。
     *
     * @param refreshAction 搜索内容变化后执行的刷新操作
     */
    RecordSearchListener(Runnable refreshAction) {
        this.refreshAction = refreshAction;
    }

    /**
     * 在搜索框插入文字后刷新记录。
     *
     * @param event 文档变化事件
     */
    @Override
    public void insertUpdate(DocumentEvent event) {
        refreshAction.run();
    }

    /**
     * 在搜索框删除文字后刷新记录。
     *
     * @param event 文档变化事件
     */
    @Override
    public void removeUpdate(DocumentEvent event) {
        refreshAction.run();
    }

    /**
     * 在搜索框属性变化后刷新记录。
     *
     * @param event 文档变化事件
     */
    @Override
    public void changedUpdate(DocumentEvent event) {
        refreshAction.run();
    }
}
