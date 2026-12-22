import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 管理账目记录，提供查询、统计、增删改和本地文件持久化功能。
 */
public class LedgerManager {
    private final Path dataFile = Paths.get("ledger-data.txt");
    private final List<LedgerEntry> entries = new ArrayList<>();
    private int nextId = 1;

    /**
     * 创建账目管理器并加载已有的本地账本数据。
     *
     * @throws IOException 当账本文件无法读取或数据格式错误时抛出
     */
    public LedgerManager() throws IOException {
        load();
    }

    /**
     * 获取全部账目，并按日期和编号倒序排列。
     *
     * @return 新的账目列表，避免外部直接修改内部集合
     */
    public List<LedgerEntry> getEntries() {
        List<LedgerEntry> result = new ArrayList<>(entries);
        result.sort(Comparator.comparing(LedgerEntry::getDate).reversed()
                .thenComparing(Comparator.comparingInt(LedgerEntry::getId).reversed()));
        return result;
    }

    /**
     * 获取指定月份的全部账目。
     *
     * @param month 指定年月
     * @return 该月份的账目列表
     */
    public List<LedgerEntry> getEntriesForMonth(YearMonth month) {
        List<LedgerEntry> result = new ArrayList<>();
        for (LedgerEntry entry : getEntries()) {
            if (YearMonth.from(entry.getDate()).equals(month)) {
                result.add(entry);
            }
        }
        return result;
    }

    /**
     * 新增一条账目并立即保存到本地文件。
     *
     * @param date 收支日期
     * @param type 收支类型
     * @param category 收支类别
     * @param amount 收支金额
     * @param note 备注
     * @return 新增后的账目对象
     * @throws IOException 当数据保存失败时抛出
     */
    public LedgerEntry add(LocalDate date, String type, String category,
                           BigDecimal amount, String note) throws IOException {
        LedgerEntry entry = new LedgerEntry(nextId, date, type, clean(category),
                amount, clean(note));
        entries.add(entry);
        try {
            save();
        } catch (IOException exception) {
            entries.remove(entry);
            throw exception;
        }
        nextId++;
        return entry;
    }

    /**
     * 修改指定编号的账目并保存。
     *
     * @param id 账目编号
     * @param date 新日期
     * @param type 新收支类型
     * @param category 新类别
     * @param amount 新金额
     * @param note 新备注
     * @return 找到并修改成功时返回 true，否则返回 false
     * @throws IOException 当数据保存失败时抛出
     */
    public boolean update(int id, LocalDate date, String type, String category,
                          BigDecimal amount, String note) throws IOException {
        LedgerEntry entry = findById(id);
        if (entry == null) {
            return false;
        }

        LocalDate oldDate = entry.getDate();
        String oldType = entry.getType();
        String oldCategory = entry.getCategory();
        BigDecimal oldAmount = entry.getAmount();
        String oldNote = entry.getNote();

        entry.setDate(date);
        entry.setType(type);
        entry.setCategory(clean(category));
        entry.setAmount(amount);
        entry.setNote(clean(note));
        try {
            save();
        } catch (IOException exception) {
            entry.setDate(oldDate);
            entry.setType(oldType);
            entry.setCategory(oldCategory);
            entry.setAmount(oldAmount);
            entry.setNote(oldNote);
            throw exception;
        }
        return true;
    }

    /**
     * 删除指定编号的账目并保存。
     *
     * @param id 账目编号
     * @return 找到并删除成功时返回 true，否则返回 false
     * @throws IOException 当数据保存失败时抛出
     */
    public boolean delete(int id) throws IOException {
        LedgerEntry entry = findById(id);
        if (entry == null) {
            return false;
        }
        entries.remove(entry);
        try {
            save();
        } catch (IOException exception) {
            entries.add(entry);
            throw exception;
        }
        return true;
    }

    /**
     * 统计指定账目集合中某一收支类型的金额合计。
     *
     * @param type 要统计的收支类型
     * @param source 参与统计的账目集合
     * @return 金额合计
     */
    public BigDecimal getTotal(String type, List<LedgerEntry> source) {
        BigDecimal total = BigDecimal.ZERO;
        for (LedgerEntry entry : source) {
            if (entry.getType().equals(type)) {
                total = total.add(entry.getAmount());
            }
        }
        return total;
    }

    /**
     * 根据编号在内部集合中查找账目。
     *
     * @param id 账目编号
     * @return 找到的账目，不存在时返回 null
     */
    private LedgerEntry findById(int id) {
        for (LedgerEntry entry : entries) {
            if (entry.getId() == id) {
                return entry;
            }
        }
        return null;
    }

    /**
     * 从本地账本文件读取并解析全部账目。
     *
     * @throws IOException 当文件读取失败或某行数据格式错误时抛出
     */
    private void load() throws IOException {
        if (!Files.exists(dataFile)) {
            return;
        }

        List<String> lines = Files.readAllLines(dataFile, StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.trim().isEmpty()) {
                continue;
            }
            String[] fields = line.split("\\t", -1);
            if (fields.length != 6) {
                throw new IOException("账本文件第 " + (i + 1) + " 行格式有误。");
            }
            try {
                int id = Integer.parseInt(fields[0]);
                LocalDate date = LocalDate.parse(fields[1]);
                String type = fields[2];
                BigDecimal amount = new BigDecimal(fields[4]);
                entries.add(new LedgerEntry(id, date, type, fields[3], amount, fields[5]));
                nextId = Math.max(nextId, id + 1);
            } catch (RuntimeException exception) {
                throw new IOException("账本文件第 " + (i + 1) + " 行无法读取。", exception);
            }
        }
    }

    /**
     * 将内存中的全部账目写入本地账本文件。
     *
     * @throws IOException 当文件写入失败时抛出
     */
    private void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (LedgerEntry entry : entries) {
            lines.add(entry.getId() + "\t" + entry.getDate() + "\t" + entry.getType()
                    + "\t" + clean(entry.getCategory()) + "\t" + entry.getAmount().toPlainString()
                    + "\t" + clean(entry.getNote()));
        }
        Files.write(dataFile, lines, StandardCharsets.UTF_8);
    }

    /**
     * 清理文本字段中的制表符、换行符和首尾空白。
     *
     * @param value 待清理文本
     * @return 清理后的文本
     */
    private String clean(String value) {
        return value.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ').trim();
    }
}
