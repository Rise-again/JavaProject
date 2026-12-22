import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 个人记账管理系统的图形主窗口，负责页面展示、账目操作和界面刷新。
 */
public class FinanceFrame {
    private static final Color NAVY = new Color(25, 35, 54);
    private static final Color NAVY_LIGHT = new Color(39, 54, 76);
    static final Color BACKGROUND = new Color(245, 247, 251);
    static final Color TEXT = new Color(35, 45, 63);
    static final Color MUTED = new Color(129, 139, 157);
    private static final Color ACCENT = new Color(42, 174, 153);
    static final Color INCOME = new Color(38, 157, 125);
    static final Color EXPENSE = new Color(224, 105, 105);
    static final Color BORDER = new Color(231, 235, 242);
    static final Font REGULAR = new Font("Microsoft YaHei UI", Font.PLAIN, 13);
    static final Font MEDIUM = new Font("Microsoft YaHei UI", Font.BOLD, 14);
    static final Font SMALL = new Font("Microsoft YaHei UI", Font.PLAIN, 11);
    private static final Font TITLE = new Font("Microsoft YaHei UI", Font.BOLD, 25);

    private final LedgerManager manager;
    private final JFrame frame = new JFrame("小账本 · 个人财务管理");
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pages = new JPanel(pageLayout);
    private final Map<String, RoundedButton> navigationButtons = new HashMap<>();

    private JLabel homeIncomeValue;
    private JLabel homeExpenseValue;
    private JLabel homeBalanceValue;
    private JLabel totalIncomeValue;
    private JLabel totalExpenseValue;
    private JLabel totalBalanceValue;
    private MonthlyChart homeTrend;
    private CategoryChart homeCategories;
    private MonthlyChart analysisTrend;
    private CategoryChart analysisCategories;
    private DefaultTableModel recentModel;
    private DefaultTableModel recordsModel;
    private JTable recordsTable;
    private JTextField searchField;
    private JComboBox<String> typeFilter;
    private List<LedgerEntry> visibleRecords = new ArrayList<>();

    /**
     * 创建个人记账管理系统主窗口并进入财务总览页面。
     *
     * @param manager 负责账目管理和持久化的管理器
     */
    public FinanceFrame(LedgerManager manager) {
        this.manager = manager;
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(1080, 700));
        frame.setSize(1360, 850);
        frame.setLocationRelativeTo(null);
        frame.setContentPane(createRoot());
        navigate("overview");
    }

    /**
     * 显示主窗口。
     */
    public void showWindow() {
        frame.setVisible(true);
    }

    /**
     * 创建包含导航栏、顶部栏和业务页面的根面板。
     *
     * @return 主窗口根面板
     */
    private JPanel createRoot() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);
        root.add(createSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BACKGROUND);
        main.add(createTopBar(), BorderLayout.NORTH);

        pages.setBackground(BACKGROUND);
        pages.add(createOverviewPage(), "overview");
        pages.add(createRecordsPage(), "records");
        pages.add(createAnalysisPage(), "analysis");
        main.add(pages, BorderLayout.CENTER);
        root.add(main, BorderLayout.CENTER);
        return root;
    }

    /**
     * 创建系统标识和页面导航按钮所在的侧边栏。
     *
     * @return 侧边导航面板
     */
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(NAVY);
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 18, 18, 18));
        sidebar.setPreferredSize(new Dimension(238, 0));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 11, 0));
        brand.setOpaque(false);
        JLabel logo = new JLabel("¥", SwingConstants.CENTER);
        logo.setOpaque(true);
        logo.setBackground(ACCENT);
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Microsoft YaHei UI", Font.BOLD, 21));
        logo.setPreferredSize(new Dimension(42, 42));
        logo.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel brandName = new JLabel("小账本");
        brandName.setForeground(Color.WHITE);
        brandName.setFont(new Font("Microsoft YaHei UI", Font.BOLD, 17));
        JLabel brandSub = new JLabel("PERSONAL FINANCE");
        brandSub.setForeground(new Color(151, 166, 187));
        brandSub.setFont(new Font("Arial", Font.PLAIN, 9));
        brandText.add(brandName);
        brandText.add(Box.createVerticalStrut(3));
        brandText.add(brandSub);
        brand.add(logo);
        brand.add(brandText);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(39));

        JLabel menuCaption = new JLabel("工作台");
        menuCaption.setForeground(new Color(133, 150, 173));
        menuCaption.setFont(SMALL);
        menuCaption.setBorder(BorderFactory.createEmptyBorder(0, 12, 10, 0));
        menuCaption.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(menuCaption);

        addNavigationButton(sidebar, "overview", "01", "财务总览");
        addNavigationButton(sidebar, "records", "02", "账目流水");
        addNavigationButton(sidebar, "analysis", "03", "统计分析");
        sidebar.add(Box.createVerticalGlue());

        JPanel localStatus = new JPanel(new BorderLayout(9, 0));
        localStatus.setOpaque(true);
        localStatus.setBackground(new Color(32, 45, 66));
        localStatus.setBorder(BorderFactory.createEmptyBorder(12, 13, 12, 10));
        localStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        JLabel statusDot = new JLabel("●");
        statusDot.setForeground(new Color(72, 199, 151));
        JLabel statusText = new JLabel("数据保存在本机");
        statusText.setForeground(new Color(199, 210, 223));
        statusText.setFont(SMALL);
        localStatus.add(statusDot, BorderLayout.WEST);
        localStatus.add(statusText, BorderLayout.CENTER);
        localStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(localStatus);
        sidebar.add(Box.createVerticalStrut(10));

        JLabel version = new JLabel("JAVA DESKTOP  ·  1.0");
        version.setForeground(new Color(112, 129, 153));
        version.setFont(new Font("Arial", Font.PLAIN, 9));
        version.setAlignmentX(Component.LEFT_ALIGNMENT);
        version.setBorder(BorderFactory.createEmptyBorder(2, 4, 0, 0));
        sidebar.add(version);
        return sidebar;
    }

    /**
     * 创建导航按钮并绑定页面切换事件。
     *
     * @param sidebar 侧边栏容器
     * @param key 页面标识
     * @param icon 按钮编号
     * @param label 页面名称
     */
    private void addNavigationButton(JPanel sidebar, String key, String icon, String label) {
        RoundedButton button = new RoundedButton(icon + "     " + label,
                new Color(33, 46, 66), new Color(185, 198, 215));
        button.setFont(MEDIUM);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 10));
        button.setPreferredSize(new Dimension(200, 47));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 47));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.addActionListener(event -> navigate(key));
        navigationButtons.put(key, button);
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(7));
    }

    /**
     * 创建显示当前位置、日期和用户标识的顶部栏。
     *
     * @return 顶部信息栏
     */
    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                BorderFactory.createEmptyBorder(0, 25, 0, 25)));
        topBar.setPreferredSize(new Dimension(100, 58));

        JLabel breadcrumb = new JLabel("我的账本  /  收支管理");
        breadcrumb.setForeground(MUTED);
        breadcrumb.setFont(REGULAR);
        topBar.add(breadcrumb, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        JLabel today = new JLabel(LocalDate.now().toString());
        today.setForeground(MUTED);
        today.setFont(REGULAR);
        JLabel avatar = new JLabel("我", SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(new Color(226, 245, 241));
        avatar.setForeground(ACCENT.darker());
        avatar.setFont(MEDIUM);
        avatar.setPreferredSize(new Dimension(34, 34));
        right.add(today);
        right.add(avatar);
        topBar.add(right, BorderLayout.EAST);
        return topBar;
    }

    /**
     * 创建财务总览页面和其中的统计卡片、图表及最近记录。
     *
     * @return 可滚动的财务总览页面
     */
    private JScrollPane createOverviewPage() {
        JPanel body = pageBody();
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JLabel month = new JLabel(YearMonth.now().getYear() + "年 " + YearMonth.now().getMonthValue() + "月");
        month.setForeground(MUTED);
        month.setFont(REGULAR);
        actions.add(month);
        actions.add(primaryButton("＋  新增记录", event -> showEntryDialog(null)));
        body.add(fullWidth(pageHeading("财务总览", "清楚掌握每一笔收入和支出", actions), 60));
        body.add(Box.createVerticalStrut(18));

        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        homeIncomeValue = new JLabel("¥0.00");
        homeExpenseValue = new JLabel("¥0.00");
        homeBalanceValue = new JLabel("¥0.00");
        stats.add(statCard("本月收入", "来自工资、兼职和其他收入", homeIncomeValue, INCOME, "＋"));
        stats.add(statCard("本月支出", "本月已记录的日常支出", homeExpenseValue, EXPENSE, "−"));
        stats.add(statCard("本月结余", "收入减去支出的剩余金额", homeBalanceValue, ACCENT, "＝"));
        stats.setPreferredSize(new Dimension(800, 124));
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 124));
        body.add(stats);
        body.add(Box.createVerticalStrut(16));

        JPanel chartRow = new JPanel(new GridLayout(1, 2, 14, 0));
        chartRow.setOpaque(false);
        homeTrend = new MonthlyChart();
        homeCategories = new CategoryChart();
        chartRow.add(chartCard("近 6 个月收支", "收入与支出走势", homeTrend, true));
        chartRow.add(chartCard("本月支出分类", "查看主要消费类别", homeCategories, false));
        chartRow.setPreferredSize(new Dimension(800, 255));
        chartRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 255));
        body.add(chartRow);
        body.add(Box.createVerticalStrut(16));

        recentModel = tableModel(new String[]{"日期", "类型", "类别", "金额", "备注"});
        JTable recentTable = styledTable(recentModel, 1, 3);
        body.add(fullWidth(tableCard("最近记录", "最近添加的收支账目", recentTable, 235), 235));
        return pageWithScroll(body);
    }

    /**
     * 创建账目流水页面以及搜索、筛选、编辑和删除控件。
     *
     * @return 可滚动的账目流水页面
     */
    private JScrollPane createRecordsPage() {
        JPanel body = pageBody();
        body.add(fullWidth(pageHeading("账目流水", "浏览、搜索和维护全部收支记录",
                primaryButton("＋  新增记录", event -> showEntryDialog(null))), 60));
        body.add(Box.createVerticalStrut(18));

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        searchField = new JTextField();
        searchField.setFont(REGULAR);
        searchField.setForeground(TEXT);
        searchField.setPreferredSize(new Dimension(330, 39));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        searchField.putClientProperty("JTextField.placeholderText", "搜索类别或备注");
        searchField.getDocument().addDocumentListener(new RecordSearchListener(this::refreshRecords));
        typeFilter = new JComboBox<>(new String[]{"全部类型", "收入", "支出"});
        typeFilter.setFont(REGULAR);
        typeFilter.setPreferredSize(new Dimension(140, 39));
        typeFilter.addActionListener(event -> refreshRecords());

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(searchField);
        filters.add(typeFilter);
        toolbar.add(filters, BorderLayout.WEST);

        JPanel rowActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rowActions.setOpaque(false);
        rowActions.add(secondaryButton("编辑所选", event -> editSelectedRecord()));
        rowActions.add(dangerButton("删除所选", event -> deleteSelectedRecord()));
        toolbar.add(rowActions, BorderLayout.EAST);
        toolbar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        body.add(toolbar);
        body.add(Box.createVerticalStrut(14));

        recordsModel = tableModel(new String[]{"编号", "日期", "类型", "类别", "金额", "备注"});
        recordsTable = styledTable(recordsModel, 2, 4);
        recordsTable.addMouseListener(new RecordRowMouseListener(this::editSelectedRecord));
        body.add(fullWidth(tableCard("全部记录", "双击一行可快速编辑", recordsTable, 460), 460));
        return pageWithScroll(body);
    }

    /**
     * 创建展示累计指标和统计图表的分析页面。
     *
     * @return 可滚动的统计分析页面
     */
    private JScrollPane createAnalysisPage() {
        JPanel body = pageBody();
        body.add(fullWidth(pageHeading("统计分析", "通过趋势和分类了解自己的收支习惯",
                primaryButton("＋  新增记录", event -> showEntryDialog(null))), 60));
        body.add(Box.createVerticalStrut(18));

        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        totalIncomeValue = new JLabel("¥0.00");
        totalExpenseValue = new JLabel("¥0.00");
        totalBalanceValue = new JLabel("¥0.00");
        stats.add(statCard("累计收入", "所有已保存的收入记录", totalIncomeValue, INCOME, "＋"));
        stats.add(statCard("累计支出", "所有已保存的支出记录", totalExpenseValue, EXPENSE, "−"));
        stats.add(statCard("累计结余", "当前账本的收支差额", totalBalanceValue, ACCENT, "＝"));
        stats.setPreferredSize(new Dimension(800, 124));
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 124));
        body.add(stats);
        body.add(Box.createVerticalStrut(16));

        JPanel chartRow = new JPanel(new GridLayout(1, 2, 14, 0));
        chartRow.setOpaque(false);
        analysisTrend = new MonthlyChart();
        analysisCategories = new CategoryChart();
        chartRow.add(chartCard("月度收支趋势", "最近 6 个月的收入与支出", analysisTrend, true));
        chartRow.add(chartCard("支出分类排行", "按类别汇总全部支出", analysisCategories, false));
        chartRow.setPreferredSize(new Dimension(800, 320));
        chartRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
        body.add(chartRow);
        return pageWithScroll(body);
    }

    /**
     * 创建具有统一背景、边距和自适应布局的页面主体。
     *
     * @return 页面主体面板
     */
    private JPanel pageBody() {
        JPanel body = new PageBody();
        body.setBackground(BACKGROUND);
        body.setBorder(BorderFactory.createEmptyBorder(23, 26, 28, 26));
        return body;
    }

    /**
     * 为页面主体添加垂直滚动能力。
     *
     * @param body 页面主体
     * @return 包含页面主体的滚动面板
     */
    private JScrollPane pageWithScroll(JPanel body) {
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    /**
     * 将组件包装成横向占满页面并具有固定高度的面板。
     *
     * @param component 被包装组件
     * @param height 面板高度
     * @return 全宽包装面板
     */
    private JPanel fullWidth(JComponent component, int height) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(component, BorderLayout.CENTER);
        wrapper.setPreferredSize(new Dimension(800, height));
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        return wrapper;
    }

    /**
     * 创建由主标题、说明文字和右侧操作组件组成的页面标题区。
     *
     * @param title 页面主标题
     * @param subtitle 页面说明
     * @param action 右侧操作组件
     * @return 页面标题面板
     */
    private JPanel pageHeading(String title, String subtitle, JComponent action) {
        JPanel heading = new JPanel(new BorderLayout(12, 0));
        heading.setOpaque(false);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(TITLE);
        titleLabel.setForeground(TEXT);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(REGULAR);
        subtitleLabel.setForeground(MUTED);
        text.add(titleLabel);
        text.add(Box.createVerticalStrut(5));
        text.add(subtitleLabel);
        heading.add(text, BorderLayout.WEST);
        if (action != null) {
            heading.add(action, BorderLayout.EAST);
        }
        heading.setPreferredSize(new Dimension(800, 60));
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        return heading;
    }

    /**
     * 创建显示收支指标的统计卡片。
     *
     * @param title 指标名称
     * @param description 指标说明
     * @param value 数值标签
     * @param accent 强调颜色
     * @param icon 图标文字
     * @return 统计卡片面板
     */
    private JPanel statCard(String title, String description, JLabel value, Color accent, String icon) {
        SurfacePanel card = new SurfacePanel(new BorderLayout(10, 6));
        card.setBorder(BorderFactory.createEmptyBorder(15, 17, 14, 17));
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        JLabel label = new JLabel(title);
        label.setFont(MEDIUM);
        label.setForeground(MUTED);
        JLabel badge = new JLabel(icon, SwingConstants.CENTER);
        badge.setOpaque(true);
        badge.setBackground(withAlpha(accent, 28));
        badge.setForeground(accent);
        badge.setFont(new Font("Microsoft YaHei UI", Font.BOLD, 14));
        badge.setPreferredSize(new Dimension(29, 29));
        top.add(label, BorderLayout.WEST);
        top.add(badge, BorderLayout.EAST);
        value.setFont(new Font("Microsoft YaHei UI", Font.BOLD, 25));
        value.setForeground(TEXT);
        JLabel hint = new JLabel(description);
        hint.setFont(SMALL);
        hint.setForeground(MUTED);
        card.add(top, BorderLayout.NORTH);
        JPanel middle = new JPanel(new BorderLayout());
        middle.setOpaque(false);
        middle.add(value, BorderLayout.CENTER);
        card.add(middle, BorderLayout.CENTER);
        card.add(hint, BorderLayout.SOUTH);
        card.setPreferredSize(new Dimension(200, 124));
        return card;
    }

    /**
     * 创建包含标题、说明和可选图例的图表卡片。
     *
     * @param title 卡片标题
     * @param subtitle 卡片说明
     * @param chart 图表组件
     * @param showLegend 是否显示收入支出图例
     * @return 图表卡片面板
     */
    private JPanel chartCard(String title, String subtitle, JComponent chart, boolean showLegend) {
        SurfacePanel card = new SurfacePanel(new BorderLayout(0, 9));
        card.setBorder(BorderFactory.createEmptyBorder(15, 17, 14, 17));
        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(MEDIUM);
        titleLabel.setForeground(TEXT);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(SMALL);
        subtitleLabel.setForeground(MUTED);
        labels.add(titleLabel);
        labels.add(Box.createVerticalStrut(3));
        labels.add(subtitleLabel);
        header.add(labels, BorderLayout.WEST);
        if (showLegend) {
            JPanel legend = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
            legend.setOpaque(false);
            legend.add(legendItem("收入", INCOME));
            legend.add(legendItem("支出", EXPENSE));
            header.add(legend, BorderLayout.EAST);
        }
        card.add(header, BorderLayout.NORTH);
        card.add(chart, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(400, 255));
        return card;
    }

    /**
     * 创建包含颜色标记和图例文字的图例项。
     *
     * @param text 图例文字
     * @param color 标记颜色
     * @return 图例项面板
     */
    private JPanel legendItem(String text, Color color) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        item.setOpaque(false);
        JLabel dot = new JLabel("●");
        dot.setForeground(color);
        dot.setFont(SMALL);
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        label.setFont(SMALL);
        item.add(dot);
        item.add(label);
        return item;
    }

    /**
     * 创建包含标题和可滚动表格的卡片。
     *
     * @param title 卡片标题
     * @param subtitle 卡片说明
     * @param table 表格组件
     * @param height 卡片高度
     * @return 表格卡片面板
     */
    private JPanel tableCard(String title, String subtitle, JTable table, int height) {
        SurfacePanel card = new SurfacePanel(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(15, 17, 12, 17));
        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(MEDIUM);
        titleLabel.setForeground(TEXT);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(SMALL);
        subtitleLabel.setForeground(MUTED);
        labels.add(titleLabel);
        labels.add(Box.createVerticalStrut(3));
        labels.add(subtitleLabel);
        card.add(labels, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBackground(Color.WHITE);
        scroll.setPreferredSize(new Dimension(800, height - 66));
        card.add(scroll, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(800, height));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        return card;
    }

    /**
     * 创建禁止直接编辑单元格的表格模型。
     *
     * @param columns 列名数组
     * @return 只读表格模型
     */
    private DefaultTableModel tableModel(String[] columns) {
        return new ReadOnlyTableModel(columns);
    }

    /**
     * 创建并配置账目表格的样式、表头和单元格渲染器。
     *
     * @param model 表格数据模型
     * @param typeColumn 收支类型列
     * @param amountColumn 金额列
     * @return 已配置样式的表格
     */
    private JTable styledTable(DefaultTableModel model, int typeColumn, int amountColumn) {
        JTable table = new JTable(model);
        table.setFont(REGULAR);
        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(232, 246, 243));
        table.setSelectionForeground(TEXT);
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(false);
        table.setDefaultRenderer(Object.class, new LedgerCellRenderer(typeColumn, amountColumn));
        JTableHeader header = table.getTableHeader();
        header.setFont(SMALL);
        header.setForeground(MUTED);
        header.setBackground(new Color(249, 250, 252));
        header.setPreferredSize(new Dimension(100, 34));
        header.setReorderingAllowed(false);
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        headerRenderer.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        headerRenderer.setForeground(MUTED);
        headerRenderer.setBackground(new Color(249, 250, 252));
        header.setDefaultRenderer(headerRenderer);
        return table;
    }

    /**
     * 创建主要操作按钮。
     *
     * @param text 按钮文字
     * @param action 点击后执行的操作
     * @return 主要操作按钮
     */
    private RoundedButton primaryButton(String text, java.awt.event.ActionListener action) {
        RoundedButton button = new RoundedButton(text, ACCENT, Color.WHITE);
        button.setFont(MEDIUM);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.addActionListener(action);
        return button;
    }

    /**
     * 创建次要操作按钮。
     *
     * @param text 按钮文字
     * @param action 点击后执行的操作
     * @return 次要操作按钮
     */
    private RoundedButton secondaryButton(String text, java.awt.event.ActionListener action) {
        RoundedButton button = new RoundedButton(text, Color.WHITE, TEXT);
        button.setFont(REGULAR);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        button.addActionListener(action);
        return button;
    }

    /**
     * 创建用于删除等风险操作的危险按钮。
     *
     * @param text 按钮文字
     * @param action 点击后执行的操作
     * @return 危险操作按钮
     */
    private RoundedButton dangerButton(String text, java.awt.event.ActionListener action) {
        RoundedButton button = new RoundedButton(text, new Color(255, 245, 245), EXPENSE);
        button.setFont(REGULAR);
        button.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        button.addActionListener(action);
        return button;
    }

    /**
     * 切换到指定页面，更新导航按钮状态并刷新全部数据。
     *
     * @param key 目标页面标识
     */
    private void navigate(String key) {
        pageLayout.show(pages, key);
        for (Map.Entry<String, RoundedButton> entry : navigationButtons.entrySet()) {
            boolean active = entry.getKey().equals(key);
            entry.getValue().setColors(active ? NAVY_LIGHT : NAVY,
                    active ? Color.WHITE : new Color(185, 198, 215));
        }
        refreshAll();
    }

    /**
     * 刷新总览、账目流水和统计分析三个页面。
     */
    private void refreshAll() {
        refreshOverview();
        refreshRecords();
        refreshAnalysis();
    }

    /**
     * 根据当前月份和全部账目刷新财务总览页面。
     */
    private void refreshOverview() {
        if (homeIncomeValue == null) {
            return;
        }
        List<LedgerEntry> monthEntries = manager.getEntriesForMonth(YearMonth.now());
        BigDecimal income = manager.getTotal("收入", monthEntries);
        BigDecimal expense = manager.getTotal("支出", monthEntries);
        homeIncomeValue.setText(money(income));
        homeExpenseValue.setText(money(expense));
        homeBalanceValue.setText(money(income.subtract(expense)));
        homeBalanceValue.setForeground(income.compareTo(expense) >= 0 ? ACCENT.darker() : EXPENSE);
        homeTrend.setEntries(manager.getEntries());
        homeCategories.setEntries(monthEntries);

        recentModel.setRowCount(0);
        List<LedgerEntry> entries = manager.getEntries();
        for (int i = 0; i < Math.min(7, entries.size()); i++) {
            LedgerEntry entry = entries.get(i);
            recentModel.addRow(new Object[]{entry.getDate(), entry.getType(), entry.getCategory(),
                    money(entry.getAmount()), entry.getNote()});
        }
        homeTrend.repaint();
        homeCategories.repaint();
    }

    /**
     * 根据搜索关键字和收支类型筛选并刷新账目流水表格。
     */
    private void refreshRecords() {
        if (recordsModel == null) {
            return;
        }
        String query = searchField == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        String type = typeFilter == null ? "全部类型" : String.valueOf(typeFilter.getSelectedItem());
        visibleRecords = new ArrayList<>();
        recordsModel.setRowCount(0);
        for (LedgerEntry entry : manager.getEntries()) {
            if (!"全部类型".equals(type) && !type.equals(entry.getType())) {
                continue;
            }
            String searchable = (entry.getCategory() + " " + entry.getNote()).toLowerCase(Locale.ROOT);
            if (!query.isEmpty() && !searchable.contains(query)) {
                continue;
            }
            visibleRecords.add(entry);
            recordsModel.addRow(new Object[]{entry.getId(), entry.getDate(), entry.getType(),
                    entry.getCategory(), money(entry.getAmount()), entry.getNote()});
        }
    }

    /**
     * 根据全部账目刷新累计指标和统计分析图表。
     */
    private void refreshAnalysis() {
        if (totalIncomeValue == null) {
            return;
        }
        List<LedgerEntry> entries = manager.getEntries();
        BigDecimal income = manager.getTotal("收入", entries);
        BigDecimal expense = manager.getTotal("支出", entries);
        totalIncomeValue.setText(money(income));
        totalExpenseValue.setText(money(expense));
        totalBalanceValue.setText(money(income.subtract(expense)));
        totalBalanceValue.setForeground(income.compareTo(expense) >= 0 ? ACCENT.darker() : EXPENSE);
        analysisTrend.setEntries(entries);
        analysisCategories.setEntries(entries);
        analysisTrend.repaint();
        analysisCategories.repaint();
    }

    /**
     * 显示新增或编辑账目对话框，校验输入并保存结果。
     *
     * @param existing 待编辑账目；为 null 时表示新增账目
     */
    private void showEntryDialog(LedgerEntry existing) {
        JTextField dateField = inputField(existing == null ? LocalDate.now().toString() : existing.getDate().toString());
        JComboBox<String> typeField = new JComboBox<>(new String[]{"支出", "收入"});
        typeField.setFont(REGULAR);
        typeField.setSelectedItem(existing == null ? "支出" : existing.getType());
        JTextField categoryField = inputField(existing == null ? "" : existing.getCategory());
        JTextField amountField = inputField(existing == null ? "" : existing.getAmount().toPlainString());
        JTextField noteField = inputField(existing == null ? "" : existing.getNote());

        JPanel form = new JPanel(new GridLayout(5, 1, 0, 9));
        form.setBackground(Color.WHITE);
        form.setPreferredSize(new Dimension(410, 342));
        form.add(formRow("日期  ·  yyyy-MM-dd", dateField));
        form.add(formRow("收支类型", typeField));
        form.add(formRow("类别", categoryField));
        form.add(formRow("金额  ·  最多两位小数", amountField));
        form.add(formRow("备注", noteField));

        int result = JOptionPane.showConfirmDialog(frame, form,
                existing == null ? "新增收支记录" : "编辑收支记录",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            String type = String.valueOf(typeField.getSelectedItem());
            String category = categoryField.getText().trim();
            BigDecimal amount = new BigDecimal(amountField.getText().trim())
                    .setScale(2, RoundingMode.UNNECESSARY);
            String note = noteField.getText().trim();
            if (category.isEmpty()) {
                throw new IllegalArgumentException("请填写类别。");
            }
            if (amount.signum() <= 0) {
                throw new IllegalArgumentException("金额必须大于 0。");
            }
            if (existing == null) {
                manager.add(date, type, category, amount, note);
            } else {
                manager.update(existing.getId(), date, type, category, amount, note);
            }
            refreshAll();
        } catch (DateTimeParseException exception) {
            showValidationError("日期格式不正确，请使用 yyyy-MM-dd。");
        } catch (NumberFormatException | ArithmeticException exception) {
            showValidationError("金额格式不正确，请输入最多两位小数的数字。");
        } catch (IllegalArgumentException exception) {
            showValidationError(exception.getMessage());
        } catch (IOException exception) {
            showValidationError("账本保存失败。\n" + exception.getMessage());
        }
    }

    /**
     * 创建包含说明标签和输入控件的表单行。
     *
     * @param labelText 标签文字
     * @param field 输入控件
     * @return 表单行面板
     */
    private JPanel formRow(String labelText, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(0, 5));
        row.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(SMALL);
        label.setForeground(MUTED);
        row.add(label, BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    /**
     * 创建统一样式的文本输入框。
     *
     * @param value 初始文字
     * @return 文本输入框
     */
    private JTextField inputField(String value) {
        JTextField field = new JTextField(value);
        field.setFont(REGULAR);
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        return field;
    }

    /**
     * 打开当前选中账目的编辑对话框。
     */
    private void editSelectedRecord() {
        LedgerEntry selected = selectedRecord();
        if (selected == null) {
            showValidationError("请先选择一条记录。");
            return;
        }
        showEntryDialog(selected);
    }

    /**
     * 在用户确认后删除当前选中的账目。
     */
    private void deleteSelectedRecord() {
        LedgerEntry selected = selectedRecord();
        if (selected == null) {
            showValidationError("请先选择一条记录。");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(frame,
                "确定删除「" + selected.getCategory() + "」这条记录吗？",
                "删除记录", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            try {
                manager.delete(selected.getId());
                refreshAll();
            } catch (IOException exception) {
                showValidationError("账本保存失败。\n" + exception.getMessage());
            }
        }
    }

    /**
     * 获取账目表格中当前选中的账目对象。
     *
     * @return 选中的账目；未选择时返回 null
     */
    private LedgerEntry selectedRecord() {
        if (recordsTable == null) {
            return null;
        }
        int row = recordsTable.getSelectedRow();
        if (row < 0 || row >= visibleRecords.size()) {
            return null;
        }
        return visibleRecords.get(row);
    }

    /**
     * 显示输入校验或保存错误提示。
     *
     * @param message 错误信息
     */
    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(frame, message, "请检查输入", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * 请求重绘总览和统计分析页面中的图表。
     */
    private void refreshCharts() {
        if (homeTrend != null) homeTrend.repaint();
        if (homeCategories != null) homeCategories.repaint();
        if (analysisTrend != null) analysisTrend.repaint();
        if (analysisCategories != null) analysisCategories.repaint();
    }

    /**
     * 将金额格式化为带人民币符号和千位分隔符的文字。
     *
     * @param amount 待格式化金额
     * @return 保留两位小数的金额文字
     */
    private static String money(BigDecimal amount) {
        return String.format(Locale.US, "¥%,.2f", amount);
    }

    /**
     * 根据基础颜色生成带透明度的颜色。
     *
     * @param color 基础颜色
     * @param alpha 透明度分量
     * @return 新的带透明度颜色
     */
    private static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.min(255, alpha));
    }

}
