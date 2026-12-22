import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 表示一条收支账目，保存编号、日期、类型、类别、金额和备注。
 */
public class LedgerEntry {
    private final int id;
    private LocalDate date;
    private String type;
    private String category;
    private BigDecimal amount;
    private String note;

    /**
     * 创建一条收支账目。
     *
     * @param id 账目编号
     * @param date 收支发生日期
     * @param type 收支类型
     * @param category 收支类别
     * @param amount 收支金额
     * @param note 备注内容
     */
    public LedgerEntry(int id, LocalDate date, String type, String category,
                       BigDecimal amount, String note) {
        this.id = id;
        this.date = date;
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.note = note;
    }

    /**
     * 获取账目编号。
     *
     * @return 账目编号
     */
    public int getId() {
        return id;
    }

    /**
     * 获取账目日期。
     *
     * @return 收支发生日期
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * 修改账目日期。
     *
     * @param date 新的收支发生日期
     */
    public void setDate(LocalDate date) {
        this.date = date;
    }

    /**
     * 获取收支类型。
     *
     * @return 收支类型
     */
    public String getType() {
        return type;
    }

    /**
     * 修改收支类型。
     *
     * @param type 新的收支类型
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * 获取收支类别。
     *
     * @return 收支类别
     */
    public String getCategory() {
        return category;
    }

    /**
     * 修改收支类别。
     *
     * @param category 新的收支类别
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * 获取收支金额。
     *
     * @return 收支金额
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * 修改收支金额。
     *
     * @param amount 新的收支金额
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * 获取账目备注。
     *
     * @return 备注内容
     */
    public String getNote() {
        return note;
    }

    /**
     * 修改账目备注。
     *
     * @param note 新的备注内容
     */
    public void setNote(String note) {
        this.note = note;
    }
}
