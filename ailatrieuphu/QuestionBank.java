import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;

public class QuestionBank {
    private final ArrayList<Question> allQuestions;

    public QuestionBank() {
        this.allQuestions = new ArrayList<>();
    }

    public void loadFromFile(String filePath) throws IOException {
        allQuestions.clear();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                // Loại bỏ ký tự BOM nếu file được lưu từ Notepad Windows
                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split("\\|");
                if (parts.length != 7) {
                    System.out.println("[Cảnh báo] Bỏ qua dòng " + lineNumber + " sai định dạng.");
                    continue;
                }

                try {
                    int level = Integer.parseInt(parts[0].trim());
                    String content = parts[1].trim();
                    String[] options = new String[] {
                            parts[2].trim(),
                            parts[3].trim(),
                            parts[4].trim(),
                            parts[5].trim()
                    };
                    char correct = Character.toUpperCase(parts[6].trim().charAt(0));

                    if (level >= 1 && level <= 15 && correct >= 'A' && correct <= 'D') {
                        allQuestions.add(new Question(level, content, options, correct));
                    }
                } catch (Exception e) {
                    System.out.println("[Cảnh báo] Lỗi phân tích dữ liệu tại dòng " + lineNumber);
                }
            }
        }
    }

    public ArrayList<Question> generateGameQuestions() {
        ArrayList<Question> gameSet = new ArrayList<>();
        for (int level = 1; level <= 15; level++) {
            ArrayList<Question> candidates = new ArrayList<>();
            for (Question q : allQuestions) {
                if (q.getLevel() == level) {
                    candidates.add(q);
                }
            }
            if (candidates.isEmpty()) {
                throw new IllegalStateException("Thiếu câu hỏi cho cấp độ " + level + " trong ngân hàng câu hỏi!");
            }
            Collections.shuffle(candidates);
            gameSet.add(candidates.get(0));
        }
        return gameSet;
    }

    public int getTotalLoaded() {
        return allQuestions.size();
    }

    public void addQuestionToFile(String filePath, Question question) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath, true), StandardCharsets.UTF_8))) {
            writer.newLine();
            String[] opts = question.getOptions();
            writer.write(String.format("%d|%s|%s|%s|%s|%s|%c",
                    question.getLevel(),
                    question.getContent().replace("|", " "),
                    opts[0].replace("|", " "),
                    opts[1].replace("|", " "),
                    opts[2].replace("|", " "),
                    opts[3].replace("|", " "),
                    question.getCorrectAnswer()));
        }
        allQuestions.add(question);
    }

    public void displayStatistics() {
        ConsoleUI.printSectionHeader("THỐNG KÊ NGÂN HÀNG CÂU HỎI (" + allQuestions.size() + " CÂU)");
        int[] counts = new int[16];
        for (Question q : allQuestions) {
            if (q.getLevel() >= 1 && q.getLevel() <= 15) {
                counts[q.getLevel()]++;
            }
        }
        ConsoleUI.printBoxTop(ConsoleUI.CYAN);
        for (int row = 1; row <= 5; row++) {
            StringBuilder line = new StringBuilder();
            for (int col = 0; col < 3; col++) {
                int lvl = row + col * 5;
                String tag = counts[lvl] == 0 ? ConsoleUI.BRIGHT_RED + " (Thiếu!)"
                        : (counts[lvl] == 1 ? ConsoleUI.YELLOW + " (Ít)   " : ConsoleUI.BRIGHT_GREEN + " (Tốt)  ");
                line.append(String.format(ConsoleUI.WHITE + "Cấp %2d: " + ConsoleUI.BOLD + "%2d câu" + tag + ConsoleUI.RESET + "   ", lvl, counts[lvl]));
            }
            ConsoleUI.printBoxLine(line.toString().trim(), ConsoleUI.CYAN, ConsoleUI.WHITE);
        }
        ConsoleUI.printBoxBottom(ConsoleUI.CYAN);
    }
}