import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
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
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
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
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FinanceFrame {
    private static final Color NAVY = new Color(25, 35, 54);
    private static final Color NAVY_LIGHT = new Color(39, 54, 76);
    private static final Color BACKGROUND = new Color(245, 247, 251);
    private static final Color TEXT = new Color(35, 45, 63);
    private static final Color MUTED = new Color(129, 139, 157);
    private static final Color ACCENT = new Color(42, 174, 153);
    private static final Color INCOME = new Color(38, 157, 125);
    private static final Color EXPENSE = new Color(224, 105, 105);
    private static final Color BORDER = new Color(231, 235, 242);
    private static final Font REGULAR = new Font("Microsoft YaHei UI", Font.PLAIN, 13);
    private static final Font MEDIUM = new Font("Microsoft YaHei UI", Font.BOLD, 14);
    private static final Font SMALL = new Font("Microsoft YaHei UI", Font.PLAIN, 11);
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

    public FinanceFrame(LedgerManager manager) {
        this.manager = manager;
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(1080, 700));
        frame.setSize(1360, 850);
        frame.setLocationRelativeTo(null);
        frame.setContentPane(createRoot());
        navigate("overview");
    }

    public void showWindow() {
        frame.setVisible(true);
    }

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
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) { refreshRecords(); }
            public void removeUpdate(DocumentEvent event) { refreshRecords(); }
            public void changedUpdate(DocumentEvent event) { refreshRecords(); }
        });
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
        recordsTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) {
                    editSelectedRecord();
                }
            }
        });
        body.add(fullWidth(tableCard("全部记录", "双击一行可快速编辑", recordsTable, 460), 460));
        return pageWithScroll(body);
    }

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

    private JPanel pageBody() {
        JPanel body = new PageBody();
        body.setBackground(BACKGROUND);
        body.setBorder(BorderFactory.createEmptyBorder(23, 26, 28, 26));
        return body;
    }

    private JScrollPane pageWithScroll(JPanel body) {
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    private JPanel fullWidth(JComponent component, int height) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(component, BorderLayout.CENTER);
        wrapper.setPreferredSize(new Dimension(800, height));
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        return wrapper;
    }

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

    private DefaultTableModel tableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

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
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        source, value, selected, focus, row, column);
                label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                label.setFont(REGULAR);
                label.setForeground(TEXT);
                label.setBackground(selected ? new Color(232, 246, 243) : Color.WHITE);
                if (column == typeColumn) {
                    label.setForeground("收入".equals(value) ? INCOME : EXPENSE);
                    label.setFont(MEDIUM);
                } else if (column == amountColumn) {
                    Object type = source.getValueAt(row, typeColumn);
                    label.setForeground("收入".equals(type) ? INCOME : EXPENSE);
                    label.setFont(MEDIUM);
                }
                return label;
            }
        });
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

    private RoundedButton primaryButton(String text, java.awt.event.ActionListener action) {
        RoundedButton button = new RoundedButton(text, ACCENT, Color.WHITE);
        button.setFont(MEDIUM);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.addActionListener(action);
        return button;
    }

    private RoundedButton secondaryButton(String text, java.awt.event.ActionListener action) {
        RoundedButton button = new RoundedButton(text, Color.WHITE, TEXT);
        button.setFont(REGULAR);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        button.addActionListener(action);
        return button;
    }

    private RoundedButton dangerButton(String text, java.awt.event.ActionListener action) {
        RoundedButton button = new RoundedButton(text, new Color(255, 245, 245), EXPENSE);
        button.setFont(REGULAR);
        button.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        button.addActionListener(action);
        return button;
    }

    private void navigate(String key) {
        pageLayout.show(pages, key);
        for (Map.Entry<String, RoundedButton> entry : navigationButtons.entrySet()) {
            boolean active = entry.getKey().equals(key);
            entry.getValue().setColors(active ? NAVY_LIGHT : NAVY,
                    active ? Color.WHITE : new Color(185, 198, 215));
        }
        refreshAll();
    }

    private void refreshAll() {
        refreshOverview();
        refreshRecords();
        refreshAnalysis();
    }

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

    private JTextField inputField(String value) {
        JTextField field = new JTextField(value);
        field.setFont(REGULAR);
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        return field;
    }

    private void editSelectedRecord() {
        LedgerEntry selected = selectedRecord();
        if (selected == null) {
            showValidationError("请先选择一条记录。");
            return;
        }
        showEntryDialog(selected);
    }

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

    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(frame, message, "请检查输入", JOptionPane.WARNING_MESSAGE);
    }

    private void refreshCharts() {
        if (homeTrend != null) homeTrend.repaint();
        if (homeCategories != null) homeCategories.repaint();
        if (analysisTrend != null) analysisTrend.repaint();
        if (analysisCategories != null) analysisCategories.repaint();
    }

    private static String money(BigDecimal amount) {
        return String.format(Locale.US, "¥%,.2f", amount);
    }

    private static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.min(255, alpha));
    }

    private static class SurfacePanel extends JPanel {
        SurfacePanel(java.awt.LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Color.WHITE);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            g.setColor(BORDER);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            g.dispose();
        }
    }

    private static class PageBody extends JPanel implements javax.swing.Scrollable {
        private int nextRow;

        PageBody() {
            setLayout(new java.awt.GridBagLayout());
        }

        protected void addImpl(Component component, Object constraints, int index) {
            if (constraints == null) {
                java.awt.GridBagConstraints grid = new java.awt.GridBagConstraints();
                grid.gridx = 0;
                grid.gridy = nextRow++;
                grid.weightx = 1;
                grid.fill = java.awt.GridBagConstraints.HORIZONTAL;
                grid.anchor = java.awt.GridBagConstraints.WEST;
                super.addImpl(component, grid, index);
            } else {
                super.addImpl(component, constraints, index);
            }
        }

        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        public int getScrollableUnitIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        public int getScrollableBlockIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
            return Math.max(40, visibleRect.height - 18);
        }

        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private static class RoundedButton extends JButton {
        private Color fill;

        RoundedButton(String text, Color fill, Color foreground) {
            super(text);
            this.fill = fill;
            setForeground(foreground);
            setBackground(fill);
            setOpaque(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        }

        void setColors(Color background, Color foreground) {
            fill = background;
            setForeground(foreground);
            repaint();
        }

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

    private static class MonthlyChart extends JPanel {
        private List<LedgerEntry> entries = Collections.emptyList();

        MonthlyChart() {
            setOpaque(false);
            setPreferredSize(new Dimension(420, 185));
        }

        void setEntries(List<LedgerEntry> entries) {
            this.entries = new ArrayList<>(entries);
            repaint();
        }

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
            for (int i = 5; i >= 0; i--) months.add(current.minusMonths(i));
            Map<YearMonth, BigDecimal[]> totals = new HashMap<>();
            for (YearMonth month : months) totals.put(month, new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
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
            g.setFont(SMALL);
            for (int line = 0; line <= 3; line++) {
                int y = top + chartHeight * line / 3;
                g.setColor(new Color(237, 240, 245));
                g.drawLine(left, y, left + chartWidth, y);
                g.setColor(MUTED);
                String label = hasData ? compactAmount(max * (3 - line) / 3.0) : "0";
                g.drawString(label, 1, y + 4);
            }
            if (!hasData) {
                g.setColor(MUTED);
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
                g.setColor(INCOME);
                g.fillRoundRect(center - barWidth - 2, top + chartHeight - incomeHeight,
                        barWidth, Math.max(2, incomeHeight), 7, 7);
                g.setColor(EXPENSE);
                g.fillRoundRect(center + 2, top + chartHeight - expenseHeight,
                        barWidth, Math.max(2, expenseHeight), 7, 7);
                g.setColor(MUTED);
                String monthLabel = String.format(Locale.ROOT, "%02d月", months.get(i).getMonthValue());
                int labelWidth = g.getFontMetrics().stringWidth(monthLabel);
                g.drawString(monthLabel, center - labelWidth / 2, getHeight() - 5);
            }
            g.dispose();
        }

        private String compactAmount(double value) {
            if (value >= 10000) return String.format(Locale.US, "%.0f万", value / 10000);
            if (value >= 1000) return String.format(Locale.US, "%.1f千", value / 1000);
            return String.format(Locale.US, "%.0f", value);
        }
    }

    private static class CategoryChart extends JPanel {
        private List<LedgerEntry> entries = Collections.emptyList();

        CategoryChart() {
            setOpaque(false);
            setPreferredSize(new Dimension(320, 185));
        }

        void setEntries(List<LedgerEntry> entries) {
            this.entries = new ArrayList<>(entries);
            repaint();
        }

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
                g.setFont(REGULAR);
                g.setColor(MUTED);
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
            Color[] colors = {new Color(86, 167, 225), new Color(90, 190, 164),
                    new Color(240, 172, 98), new Color(167, 137, 221), new Color(228, 122, 141)};

            g.setFont(SMALL);
            for (int i = 0; i < count; i++) {
                Map.Entry<String, BigDecimal> item = categories.get(i);
                int y = 8 + i * rowHeight;
                g.setColor(TEXT);
                String name = item.getKey();
                if (name.length() > 5) name = name.substring(0, 5) + "…";
                g.drawString(name, 2, y + 16);
                g.setColor(new Color(240, 243, 247));
                g.fillRoundRect(barX, y + 5, barWidth, 13, 8, 8);
                g.setColor(colors[i % colors.length]);
                int fillWidth = Math.max(5, (int) (barWidth * item.getValue().doubleValue() / max));
                g.fillRoundRect(barX, y + 5, fillWidth, 13, 8, 8);
                g.setColor(MUTED);
                String value = compactMoney(item.getValue());
                int valueX = getWidth() - valueWidth + 2;
                g.drawString(value, valueX, y + 16);
            }
            g.dispose();
        }

        private String compactMoney(BigDecimal amount) {
            double value = amount.doubleValue();
            if (value >= 10000) return String.format(Locale.US, "¥%.1f万", value / 10000);
            return String.format(Locale.US, "¥%.0f", value);
        }
    }
}
