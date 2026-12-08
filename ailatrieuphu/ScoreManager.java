import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Quản lý bảng xếp hạng người chơi, lưu trữ ra file văn bản UTF-8.
 */
public class ScoreManager {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static class ScoreEntry {
        private final String playerName;
        private final int questionsPassed;
        private final long prize;
        private final String status;
        private final String dateTime;

        public ScoreEntry(String playerName, int questionsPassed, long prize, String status, String dateTime) {
            this.playerName = playerName;
            this.questionsPassed = questionsPassed;
            this.prize = prize;
            this.status = status;
            this.dateTime = dateTime;
        }

        public String getPlayerName() { return playerName; }
        public int getQuestionsPassed() { return questionsPassed; }
        public long getPrize() { return prize; }
        public String getStatus() { return status; }
        public String getDateTime() { return dateTime; }
    }

    private final String filePath;
    private final List<ScoreEntry> entries = new ArrayList<>();

    public ScoreManager(String filePath) {
        this.filePath = filePath;
        load();
    }

    public void load() {
        entries.clear();
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|");
                if (parts.length != 5) continue;
                try {
                    String name = parts[0].trim();
                    int passed = Integer.parseInt(parts[1].trim());
                    long prize = Long.parseLong(parts[2].trim());
                    String status = parts[3].trim();
                    String time = parts[4].trim();
                    entries.add(new ScoreEntry(name, passed, prize, status, time));
                } catch (NumberFormatException ignored) {
                }
            }
            sortEntries();
        } catch (IOException ignored) {
        }
    }

    public void addScore(String playerName, int questionsPassed, long prize, String status) {
        String safeName = playerName.replace("|", " ").trim();
        if (safeName.isEmpty()) safeName = "Người chơi";
        String now = LocalDateTime.now().format(DATE_FORMAT);
        entries.add(new ScoreEntry(safeName, questionsPassed, prize, status, now));
        sortEntries();
        save();
    }

    private void sortEntries() {
        entries.sort((a, b) -> {
            int cmp = Long.compare(b.prize, a.prize);
            if (cmp != 0) return cmp;
            return Integer.compare(b.questionsPassed, a.questionsPassed);
        });
    }

    private void save() {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            writer.write("# Định dạng: playerName|questionsPassed|prize|status|dateTime");
            writer.newLine();
            for (ScoreEntry e : entries) {
                writer.write(String.format("%s|%d|%d|%s|%s",
                        e.playerName, e.questionsPassed, e.prize, e.status, e.dateTime));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println(ConsoleUI.RED + "Không thể lưu bảng xếp hạng: " + e.getMessage() + ConsoleUI.RESET);
        }
    }

    public void displayTopScores(int limit) {
        ConsoleUI.printSectionHeader("BẢNG XẾP HẠNG TOP " + limit + " NGƯỜI CHƠI");
        if (entries.isEmpty()) {
            ConsoleUI.printBoxTop(ConsoleUI.CYAN);
            ConsoleUI.printBoxCentered("Chưa có dữ liệu lượt chơi nào. Hãy là người đầu tiên!", ConsoleUI.CYAN, ConsoleUI.YELLOW);
            ConsoleUI.printBoxBottom(ConsoleUI.CYAN);
            return;
        }

        ConsoleUI.printBoxTop(ConsoleUI.CYAN);
        String header = String.format("%-4s %-17s %-5s %-18s %-12s %-10s",
                "TOP", "TÊN NGƯỜI CHƠI", "CÂU", "TIỀN THƯỞNG", "KẾT QUẢ", "NGÀY CHƠI");
        ConsoleUI.printBoxLine(header, ConsoleUI.CYAN, ConsoleUI.BRIGHT_YELLOW + ConsoleUI.BOLD);
        ConsoleUI.printBoxDivider(ConsoleUI.CYAN);

        int count = Math.min(limit, entries.size());
        for (int i = 0; i < count; i++) {
            ScoreEntry e = entries.get(i);
            String name = e.playerName.length() > 16 ? e.playerName.substring(0, 13) + "..." : e.playerName;
            String dateShort = e.dateTime.length() >= 10 ? e.dateTime.substring(0, 10) : e.dateTime;
            String row = String.format("#%-3d %-17s %2d/15 %-18s %-12s %-10s",
                    i + 1, name, e.questionsPassed, ConsoleUI.formatVND(e.prize), e.status, dateShort);
            String color = (i == 0) ? ConsoleUI.BRIGHT_GREEN + ConsoleUI.BOLD
                    : (i <= 2 ? ConsoleUI.BRIGHT_CYAN : ConsoleUI.WHITE);
            ConsoleUI.printBoxLine(row, ConsoleUI.CYAN, color);
        }
        ConsoleUI.printBoxBottom(ConsoleUI.CYAN);
    }
}
