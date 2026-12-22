import javax.swing.JPanel;
import javax.swing.Scrollable;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Rectangle;

/**
 * 组织可滚动页面内容的自定义面板。
 */
final class PageBody extends JPanel implements Scrollable {
    private int nextRow;

    /**
     * 创建使用网格袋布局的页面主体。
     */
    PageBody() {
        setLayout(new GridBagLayout());
    }

    /**
     * 按添加顺序将组件放入下一行，并支持显式指定布局约束。
     *
     * @param component 被添加的组件
     * @param constraints 布局约束，为 null 时使用默认的纵向排列约束
     * @param index 组件在容器中的序号
     */
    @Override
    protected void addImpl(Component component, Object constraints, int index) {
        if (constraints == null) {
            GridBagConstraints grid = new GridBagConstraints();
            grid.gridx = 0;
            grid.gridy = nextRow++;
            grid.weightx = 1;
            grid.fill = GridBagConstraints.HORIZONTAL;
            grid.anchor = GridBagConstraints.WEST;
            super.addImpl(component, grid, index);
        } else {
            super.addImpl(component, constraints, index);
        }
    }

    /**
     * 获取可滚动视口建议的页面首选尺寸。
     *
     * @return 页面首选尺寸
     */
    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    /**
     * 获取滚动条每次移动的基本距离。
     *
     * @param visibleRect 当前可见区域
     * @param orientation 滚动方向
     * @param direction 滚动方向正负值
     * @return 18 像素的滚动距离
     */
    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 18;
    }

    /**
     * 获取翻页滚动的距离。
     *
     * @param visibleRect 当前可见区域
     * @param orientation 滚动方向
     * @param direction 滚动方向正负值
     * @return 根据可见区域高度计算的翻页距离
     */
    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return Math.max(40, visibleRect.height - 18);
    }

    /**
     * 判断页面宽度是否始终跟随视口宽度。
     *
     * @return 始终返回 true
     */
    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    /**
     * 判断页面高度是否始终跟随视口高度。
     *
     * @return 始终返回 false，使内容超出时可垂直滚动
     */
    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
