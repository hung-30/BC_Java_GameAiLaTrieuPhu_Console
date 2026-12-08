import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    private static final String QUESTIONS_FILE = "questions.txt";
    private static final String SCORES_FILE = "scores.txt";

    public static void main(String[] args) {
        ConsoleUI.initUtf8Console();
        QuestionBank bank = new QuestionBank();

        try {
            bank.loadFromFile(QUESTIONS_FILE);
        } catch (IOException e) {
            System.err.println(ConsoleUI.BRIGHT_RED + "Lỗi: Không thể đọc file '" + QUESTIONS_FILE
                    + "'. Hãy kiểm tra lại đường dẫn file!" + ConsoleUI.RESET);
            return;
        }

        ScoreManager scoreManager = new ScoreManager(SCORES_FILE);
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        ConsoleUI.printLogo();
        System.out.println(ConsoleUI.BRIGHT_GREEN + "  ✔ Đã tải thành công " + bank.getTotalLoaded()
                + " câu hỏi từ " + QUESTIONS_FILE + ConsoleUI.RESET);

        boolean running = true;
        while (running) {
            printMainMenu();
            System.out.print(ConsoleUI.BRIGHT_WHITE + "  Nhập lựa chọn của bạn (0-3): " + ConsoleUI.RESET);
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    playNewGame(bank, scoreManager, scanner);
                    break;
                case "2":
                    scoreManager.displayTopScores(10);
                    waitForEnter(scanner);
                    break;
                case "3":
                    showRulesAndLadder(scanner);
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println(ConsoleUI.RED + "  >> Lựa chọn không hợp lệ! Vui lòng nhập từ 0 đến 3." + ConsoleUI.RESET);
            }
        }

        System.out.println(ConsoleUI.BRIGHT_CYAN + "\n  Cảm ơn bạn đã tham gia Ai là triệu phú! Hẹn gặp lại." + ConsoleUI.RESET);
        scanner.close();
    }

    private static void printMainMenu() {
        System.out.println();
        ConsoleUI.printBoxTop(ConsoleUI.BRIGHT_YELLOW);
        ConsoleUI.printBoxCentered("MENU CHÍNH", ConsoleUI.BRIGHT_YELLOW, ConsoleUI.BRIGHT_CYAN + ConsoleUI.BOLD);
        ConsoleUI.printBoxDivider(ConsoleUI.BRIGHT_YELLOW);
        ConsoleUI.printBoxLine("1. Bắt đầu chơi mới", ConsoleUI.BRIGHT_YELLOW, ConsoleUI.BRIGHT_GREEN + ConsoleUI.BOLD);
        ConsoleUI.printBoxLine("2. Bảng xếp hạng (Top 10)", ConsoleUI.BRIGHT_YELLOW, ConsoleUI.WHITE);
        ConsoleUI.printBoxLine("3. Luật chơi & Thang tiền thưởng", ConsoleUI.BRIGHT_YELLOW, ConsoleUI.WHITE);
        ConsoleUI.printBoxLine("0. Thoát chương trình", ConsoleUI.BRIGHT_YELLOW, ConsoleUI.RED);
        ConsoleUI.printBoxBottom(ConsoleUI.BRIGHT_YELLOW);
    }

    private static void playNewGame(QuestionBank bank, ScoreManager scoreManager, Scanner scanner) {
        System.out.print(ConsoleUI.BRIGHT_CYAN + "\n  Nhập tên người chơi (Enter để mặc định 'Người chơi'): " + ConsoleUI.RESET);
        String playerName = scanner.nextLine().trim();
        if (playerName.isEmpty()) {
            playerName = "Người chơi";
        }

        boolean playAgain = true;
        while (playAgain) {
            try {
                ArrayList<Question> gameQuestions = bank.generateGameQuestions();
                MillionaireGame game = new MillionaireGame(gameQuestions, scanner, playerName, scoreManager);
                game.start();
            } catch (IllegalStateException e) {
                System.err.println(ConsoleUI.BRIGHT_RED + "  Lỗi dữ liệu: " + e.getMessage() + ConsoleUI.RESET);
                break;
            }

            System.out.print(ConsoleUI.BRIGHT_YELLOW + "\n  Bạn có muốn chơi lượt mới không? (Y/N): " + ConsoleUI.RESET);
            String choice = scanner.nextLine().trim().toUpperCase();
            playAgain = choice.equals("Y");
        }
    }

    private static void showRulesAndLadder(Scanner scanner) {
        ConsoleUI.printSectionHeader("LUẬT CHƠI AI LÀ TRIỆU PHÚ");
        ConsoleUI.printBoxTop(ConsoleUI.CYAN);
        ConsoleUI.printBoxLine("• Người chơi vượt qua 15 câu hỏi trắc nghiệm tăng dần độ khó.", ConsoleUI.CYAN, ConsoleUI.WHITE);
        ConsoleUI.printBoxLine("• Có 3 mốc quan trọng: Câu 5 (5 triệu), Câu 10 (22 triệu), Câu 15 (500 triệu).", ConsoleUI.CYAN, ConsoleUI.WHITE);
        ConsoleUI.printBoxLine("• Trả lời sai sẽ nhận tiền thưởng theo mốc an toàn gần nhất đã qua.", ConsoleUI.CYAN, ConsoleUI.WHITE);
        ConsoleUI.printBoxLine("• Có thể chọn [S] Dừng chơi để bảo toàn số tiền thưởng hiện có.", ConsoleUI.CYAN, ConsoleUI.WHITE);
        ConsoleUI.printBoxLine("• 4 quyền trợ giúp: 50:50, Gọi người thân, Hỏi khán giả, Nhà thông thái (từ câu 6).", ConsoleUI.CYAN, ConsoleUI.WHITE);
        ConsoleUI.printBoxBottom(ConsoleUI.CYAN);

        MillionaireGame.displayPrizeLadder(0);
        waitForEnter(scanner);
    }

    private static void waitForEnter(Scanner scanner) {
        System.out.print(ConsoleUI.DIM + "\n  Nhấn Enter để tiếp tục..." + ConsoleUI.RESET);
        scanner.nextLine();
    }
}
