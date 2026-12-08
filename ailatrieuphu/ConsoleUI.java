import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Tiện ích hiển thị giao diện Console đẹp mắt (màu ANSI, khung Unicode, ngắt dòng tự động).
 */
public class ConsoleUI {
    // Đã tắt mã màu ANSI để phù hợp với console không hỗ trợ màu (ví dụ CMD/một số IDE).
    // Nếu muốn bật lại màu, chỉ cần khôi phục các chuỗi "\u001B[..m" tương ứng.
    public static final String RESET = "";
    public static final String BOLD = "";
    public static final String DIM = "";

    public static final String RED = "";
    public static final String GREEN = "";
    public static final String YELLOW = "";
    public static final String BLUE = "";
    public static final String PURPLE = "";
    public static final String CYAN = "";
    public static final String WHITE = "";

    public static final String BRIGHT_RED = "";
    public static final String BRIGHT_GREEN = "";
    public static final String BRIGHT_YELLOW = "";
    public static final String BRIGHT_CYAN = "";
    public static final String BRIGHT_WHITE = "";

    public static final int BOX_WIDTH = 74;

    public static void initUtf8Console() {
        try {
            System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        } catch (Exception ignored) {
        }
    }


    private static final String[] LOGO_ART = {
            " ██  ███    █    ██     ███ ██  ███ ███ █ █    ██  █ █ █ █",
            "█  █  █     █   █  █     █  █ █  █  █   █ █    █ █ █ █ █ █",
            "████  █     █   ████     █  ██   █  ██  █ █    ██  ███ █ █",
            "█  █  █     █   █  █     █  █ █  █  █   █ █    █   █ █ █ █",
            "█  █ ███    ███ █  █     █  █ █ ███ ███ ███    █   █ █ ███"
    };

    public static void printLogo() {
        System.out.println();
        printBoxTop(BRIGHT_YELLOW);
        for (String line : LOGO_ART) {
            printBoxCentered(line, BRIGHT_YELLOW, BRIGHT_YELLOW + BOLD);
        }
        printBoxDivider(BRIGHT_YELLOW);
        printBoxCentered("*  CHƯƠNG TRÌNH TRÒ CHƠI TRÍ TUỆ - PHIÊN BẢN CONSOLE  *", BRIGHT_YELLOW, BRIGHT_CYAN);
        printBoxBottom(BRIGHT_YELLOW);
    }

    public static void printBoxTop(String color) {
        System.out.println(color + "  ╔" + "═".repeat(BOX_WIDTH) + "╗" + RESET);
    }

    public static void printBoxDivider(String color) {
        System.out.println(color + "  ╠" + "═".repeat(BOX_WIDTH) + "╣" + RESET);
    }

    public static void printBoxBottom(String color) {
        System.out.println(color + "  ╚" + "═".repeat(BOX_WIDTH) + "╝" + RESET);
    }

    public static void printBoxLine(String text, String borderColor, String textColor) {
        int innerWidth = BOX_WIDTH - 2;
        List<String> lines = wrapText(text, innerWidth);
        for (String line : lines) {
            int pad = Math.max(0, innerWidth - visibleLength(line));
            System.out.println(borderColor + "  ║ " + RESET + textColor + line + " ".repeat(pad) + borderColor + " ║" + RESET);
        }
    }

    public static void printBoxCentered(String text, String borderColor, String textColor) {
        int innerWidth = BOX_WIDTH - 2;
        int len = visibleLength(text);
        if (len >= innerWidth) {
            printBoxLine(text, borderColor, textColor);
            return;
        }
        int leftPad = (innerWidth - len) / 2;
        int rightPad = innerWidth - len - leftPad;
        System.out.println(borderColor + "  ║ " + RESET + textColor + " ".repeat(leftPad) + text + " ".repeat(rightPad) + borderColor + " ║" + RESET);
    }

    public static void printSectionHeader(String title) {
        System.out.println();
        printBoxTop(BRIGHT_CYAN);
        printBoxCentered(title, BRIGHT_CYAN, BRIGHT_YELLOW + BOLD);
        printBoxBottom(BRIGHT_CYAN);
    }

    public static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static String formatVND(long amount) {
        return String.format("%,d VNĐ", amount).replace(',', '.');
    }


    public static List<String> wrapText(String text, int maxWidth) {
        List<String> result = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            result.add("");
            return result;
        }
        if (visibleLength(text) <= maxWidth) {
            result.add(text);
            return result;
        }

        String[] words = text.split("\\s+");
        StringBuilder current = new StringBuilder();

        for (String word : words) {
            if (current.isEmpty()) {
                if (visibleLength(word) > maxWidth) {
                    result.add(word.substring(0, maxWidth));
                } else {
                    current.append(word);
                }
            } else if (visibleLength(current.toString()) + 1 + visibleLength(word) <= maxWidth) {
                current.append(" ").append(word);
            } else {
                result.add(current.toString());
                current = new StringBuilder(word);
            }
        }
        if (!current.isEmpty()) {
            result.add(current.toString());
        }
        return result;
    }


    public static int visibleLength(String s) {
        if (s == null) return 0;
        return s.replaceAll("\u001B\\[[;\\d]*m", "").length();
    }
}