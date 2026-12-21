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

public class LedgerManager {
    private final Path dataFile = Paths.get("ledger-data.txt");
    private final List<LedgerEntry> entries = new ArrayList<>();
    private int nextId = 1;

    public LedgerManager() throws IOException {
        load();
    }

    public List<LedgerEntry> getEntries() {
        List<LedgerEntry> result = new ArrayList<>(entries);
        result.sort(Comparator.comparing(LedgerEntry::getDate).reversed()
                .thenComparing(Comparator.comparingInt(LedgerEntry::getId).reversed()));
        return result;
    }

    public List<LedgerEntry> getEntriesForMonth(YearMonth month) {
        List<LedgerEntry> result = new ArrayList<>();
        for (LedgerEntry entry : getEntries()) {
            if (YearMonth.from(entry.getDate()).equals(month)) {
                result.add(entry);
            }
        }
        return result;
    }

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

    public BigDecimal getTotal(String type, List<LedgerEntry> source) {
        BigDecimal total = BigDecimal.ZERO;
        for (LedgerEntry entry : source) {
            if (entry.getType().equals(type)) {
                total = total.add(entry.getAmount());
            }
        }
        return total;
    }

    private LedgerEntry findById(int id) {
        for (LedgerEntry entry : entries) {
            if (entry.getId() == id) {
                return entry;
            }
        }
        return null;
    }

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

    private void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (LedgerEntry entry : entries) {
            lines.add(entry.getId() + "\t" + entry.getDate() + "\t" + entry.getType()
                    + "\t" + clean(entry.getCategory()) + "\t" + entry.getAmount().toPlainString()
                    + "\t" + clean(entry.getNote()));
        }
        Files.write(dataFile, lines, StandardCharsets.UTF_8);
    }

    private String clean(String value) {
        return value.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ').trim();
    }
}
