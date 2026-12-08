import java.util.ArrayList;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

public class MillionaireGame {
    public static final long[] PRIZE_MONEY = {
            1_000_000L,   // Câu 1
            2_000_000L,   // Câu 2
            3_000_000L,   // Câu 3
            4_000_000L,   // Câu 4
            5_000_000L,   // Câu 5  - MỐC AN TOÀN 1
            6_000_000L,   // Câu 6
            8_000_000L,   // Câu 7
            10_000_000L,  // Câu 8
            14_000_000L,  // Câu 9
            22_000_000L,  // Câu 10 - MỐC AN TOÀN 2
            30_000_000L,  // Câu 11
            60_000_000L,  // Câu 12
            120_000_000L, // Câu 13
            250_000_000L, // Câu 14
            500_000_000L  // Câu 15 - MỐC TRIỆU PHÚ
    };

    private final ArrayList<Question> gameQuestions;
    private final LifelineManager lifelines;
    private final Scanner scanner;
    private final String playerName;
    private final ScoreManager scoreManager;

    public MillionaireGame(ArrayList<Question> gameQuestions, Scanner scanner,
                           String playerName, ScoreManager scoreManager) {
        this.gameQuestions = gameQuestions;
        this.lifelines = new LifelineManager();
        this.scanner = scanner;
        this.playerName = playerName;
        this.scoreManager = scoreManager;
    }

    public void start() {
        printWelcomeBanner();
        long currentPrize = 0;

        for (int i = 0; i < gameQuestions.size(); i++) {
            int questionNumber = i + 1;
            Question question = gameQuestions.get(i);
            Set<Integer> eliminated = new HashSet<>();

            if (questionNumber == 6) {
                System.out.println();
                ConsoleUI.printBoxTop(ConsoleUI.BRIGHT_YELLOW);
                ConsoleUI.printBoxCentered("★ CHÚC MỪNG " + playerName.toUpperCase() + " ĐÃ VƯỢT QUA MỐC AN TOÀN 1! ★",
                        ConsoleUI.BRIGHT_YELLOW, ConsoleUI.BRIGHT_GREEN + ConsoleUI.BOLD);
                ConsoleUI.printBoxCentered("Đã mở khóa quyền trợ giúp: [Hỏi ý kiến các nhà thông thái]",
                        ConsoleUI.BRIGHT_YELLOW, ConsoleUI.BRIGHT_CYAN);
                ConsoleUI.printBoxBottom(ConsoleUI.BRIGHT_YELLOW);
            }

            boolean answered = false;
            while (!answered) {
                displayQuestion(questionNumber, question, currentPrize, eliminated);
                System.out.print(ConsoleUI.BRIGHT_WHITE + "  Lựa chọn của bạn "
                        + ConsoleUI.BRIGHT_YELLOW + "(A/B/C/D | [H] Trợ giúp | [T] Thang thưởng | [S] Dừng chơi)"
                        + ConsoleUI.BRIGHT_WHITE + ": " + ConsoleUI.RESET);
                String input = scanner.nextLine().trim().toUpperCase();

                if (input.equals("H")) {
                    handleLifeline(question, eliminated, questionNumber);
                    continue;
                }

                if (input.equals("T")) {
                    displayPrizeLadder(questionNumber);
                    continue;
                }

                if (input.equals("S")) {
                    System.out.print(ConsoleUI.YELLOW + "  Bạn chắc chắn muốn dừng cuộc chơi và mang về "
                            + ConsoleUI.formatVND(currentPrize) + "? (Y/N): " + ConsoleUI.RESET);
                    String confirm = scanner.nextLine().trim().toUpperCase();
                    if (confirm.equals("Y")) {
                        printEndSummary("BẠN ĐÃ DỪNG CUỘC CHƠI!", currentPrize, i, ConsoleUI.BRIGHT_YELLOW);
                        scoreManager.addScore(playerName, i, currentPrize, "Dừng chơi");
                        return;
                    }
                    continue;
                }

                if (input.length() == 1 && input.charAt(0) >= 'A' && input.charAt(0) <= 'D') {
                    char answer = input.charAt(0);
                    int idx = answer - 'A';

                    if (eliminated.contains(idx)) {
                        System.out.println(ConsoleUI.RED + "  >> Đáp án " + answer + " đã bị loại bởi 50:50. Vui lòng chọn phương án khác!" + ConsoleUI.RESET);
                        continue;
                    }

                    answered = true;
                    System.out.println(ConsoleUI.BRIGHT_CYAN + "\n  >> Bạn chọn phương án " + answer + ". Đang kiểm tra kết quả..." + ConsoleUI.RESET);
                    ConsoleUI.pause(650);

                    if (question.isCorrect(answer)) {
                        currentPrize = PRIZE_MONEY[i];
                        System.out.println(ConsoleUI.BRIGHT_GREEN + ConsoleUI.BOLD + "  ✔ CHÍNH XÁC! Đáp án đúng là "
                                + question.getCorrectAnswer() + ". " + question.getCorrectOptionText() + ConsoleUI.RESET);
                        System.out.println(ConsoleUI.BRIGHT_YELLOW + "  ★ Tiền thưởng hiện tại: " + ConsoleUI.formatVND(currentPrize) + ConsoleUI.RESET);

                        if (questionNumber == 5 || questionNumber == 10) {
                            System.out.println(ConsoleUI.BRIGHT_CYAN + "  ★ CHÚC MỪNG! Bạn đã chạm MỐC AN TOÀN ("
                                    + ConsoleUI.formatVND(currentPrize) + ")!" + ConsoleUI.RESET);
                        } else if (questionNumber == 15) {
                            printMillionaireVictory(currentPrize);
                            scoreManager.addScore(playerName, 15, currentPrize, "Triệu phú");
                            return;
                        }
                    } else {
                        long safePrize = calculateSafePrize(i);
                        System.out.println(ConsoleUI.BRIGHT_RED + ConsoleUI.BOLD + "  ✘ RẤT TIẾC! Đáp án đúng phải là "
                                + question.getCorrectAnswer() + ". " + question.getCorrectOptionText() + ConsoleUI.RESET);
                        printEndSummary("TRÒ CHƠI KẾT THÚC!", safePrize, i, ConsoleUI.BRIGHT_RED);
                        scoreManager.addScore(playerName, i, safePrize, "Trả lời sai");
                        return;
                    }
                } else {
                    System.out.println(ConsoleUI.RED + "  >> Lựa chọn không hợp lệ! Vui lòng nhập A, B, C, D, H, T hoặc S." + ConsoleUI.RESET);
                }
            }
        }
    }

    private void handleLifeline(Question question, Set<Integer> eliminated, int currentLevel) {
        if (!lifelines.hasAnyAvailable(currentLevel)) {
            System.out.println(ConsoleUI.RED + "  >> Bạn đã hết quyền trợ giúp khả dụng!" + ConsoleUI.RESET);
            return;
        }
        lifelines.displayMenu(currentLevel);
        System.out.print(ConsoleUI.BRIGHT_WHITE + "  Chọn số (0-4): " + ConsoleUI.RESET);
        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                lifelines.use5050(question, eliminated);
                break;
            case "2":
                lifelines.usePhoneAFriend(question, eliminated);
                break;
            case "3":
                lifelines.useAudiencePoll(question, eliminated);
                break;
            case "4":
                lifelines.useWiseMen(question, eliminated, currentLevel);
                break;
            case "0":
                break;
            default:
                System.out.println(ConsoleUI.RED + "  >> Lựa chọn trợ giúp không hợp lệ!" + ConsoleUI.RESET);
        }
    }

    private void displayQuestion(int number, Question question, long currentPrize, Set<Integer> eliminated) {
        String milestoneTag = "";
        if (number == 5) milestoneTag = ConsoleUI.BRIGHT_YELLOW + " [MỐC AN TOÀN 1]";
        else if (number == 10) milestoneTag = ConsoleUI.BRIGHT_YELLOW + " [MỐC AN TOÀN 2]";
        else if (number == 15) milestoneTag = ConsoleUI.BRIGHT_RED + " [CÂU TRIỆU PHÚ]";

        System.out.println();
        ConsoleUI.printBoxTop(ConsoleUI.BRIGHT_CYAN);
        String header = ConsoleUI.BRIGHT_WHITE + ConsoleUI.BOLD + "Người chơi: " + ConsoleUI.BRIGHT_CYAN + playerName
                + ConsoleUI.WHITE + "  |  " + ConsoleUI.BRIGHT_YELLOW + "CÂU " + number + "/15" + milestoneTag;
        ConsoleUI.printBoxLine(header, ConsoleUI.BRIGHT_CYAN, ConsoleUI.WHITE);

        String prizeInfo = ConsoleUI.WHITE + "Tiền đang có: " + ConsoleUI.BRIGHT_GREEN + ConsoleUI.formatVND(currentPrize)
                + ConsoleUI.WHITE + "  |  Thưởng câu này: " + ConsoleUI.BRIGHT_YELLOW + ConsoleUI.formatVND(PRIZE_MONEY[number - 1]);
        ConsoleUI.printBoxLine(prizeInfo, ConsoleUI.BRIGHT_CYAN, ConsoleUI.WHITE);

        ConsoleUI.printBoxDivider(ConsoleUI.BRIGHT_CYAN);
        ConsoleUI.printBoxLine("", ConsoleUI.BRIGHT_CYAN, ConsoleUI.WHITE);
        ConsoleUI.printBoxLine(question.getContent(), ConsoleUI.BRIGHT_CYAN, ConsoleUI.BRIGHT_WHITE + ConsoleUI.BOLD);
        ConsoleUI.printBoxLine("", ConsoleUI.BRIGHT_CYAN, ConsoleUI.WHITE);
        ConsoleUI.printBoxDivider(ConsoleUI.BRIGHT_CYAN);

        String[] options = question.getOptions();
        for (int i = 0; i < 4; i++) {
            char label = (char) ('A' + i);
            if (eliminated.contains(i)) {
                ConsoleUI.printBoxLine("  " + label + ". [Đã loại bởi 50:50]", ConsoleUI.BRIGHT_CYAN, ConsoleUI.DIM);
            } else {
                ConsoleUI.printBoxLine("  " + ConsoleUI.BRIGHT_YELLOW + ConsoleUI.BOLD + label + ". "
                        + ConsoleUI.RESET + ConsoleUI.BRIGHT_WHITE + options[i], ConsoleUI.BRIGHT_CYAN, ConsoleUI.WHITE);
            }
        }

        ConsoleUI.printBoxDivider(ConsoleUI.BRIGHT_CYAN);
        ConsoleUI.printBoxLine("Trợ giúp: " + lifelines.getCompactStatus(number), ConsoleUI.BRIGHT_CYAN, ConsoleUI.WHITE);
        ConsoleUI.printBoxBottom(ConsoleUI.BRIGHT_CYAN);
    }

    public static void displayPrizeLadder(int currentQuestion) {
        System.out.println();
        ConsoleUI.printBoxTop(ConsoleUI.YELLOW);
        ConsoleUI.printBoxCentered("THANG TIỀN THƯỞNG - AI LÀ TRIỆU PHÚ", ConsoleUI.YELLOW, ConsoleUI.BRIGHT_YELLOW + ConsoleUI.BOLD);
        ConsoleUI.printBoxDivider(ConsoleUI.YELLOW);
        for (int i = PRIZE_MONEY.length - 1; i >= 0; i--) {
            int qNum = i + 1;
            boolean isMilestone = (qNum == 5 || qNum == 10 || qNum == 15);
            String pointer;
            String color;
            if (qNum == currentQuestion) {
                pointer = "▶ ";
                color = ConsoleUI.BRIGHT_GREEN + ConsoleUI.BOLD;
            } else if (currentQuestion > 0 && qNum < currentQuestion) {
                pointer = "✓ ";
                color = ConsoleUI.DIM;
            } else if (isMilestone) {
                pointer = "★ ";
                color = ConsoleUI.BRIGHT_YELLOW + ConsoleUI.BOLD;
            } else {
                pointer = "  ";
                color = ConsoleUI.WHITE;
            }

            String note = (qNum == 5) ? "  [Mốc an toàn 1]"
                    : (qNum == 10 ? "  [Mốc an toàn 2]"
                    : (qNum == 15 ? "  [MỐC TRIỆU PHÚ]" : ""));
            String row = String.format("%sCâu %2d : %18s%s", pointer, qNum, ConsoleUI.formatVND(PRIZE_MONEY[i]), note);
            ConsoleUI.printBoxLine(row, ConsoleUI.YELLOW, color);
        }
        ConsoleUI.printBoxBottom(ConsoleUI.YELLOW);
    }

    private long calculateSafePrize(int answeredCorrectCount) {
        if (answeredCorrectCount >= 10) {
            return PRIZE_MONEY[9];
        }
        if (answeredCorrectCount >= 5) {
            return PRIZE_MONEY[4];
        }
        return 0L;
    }

    private void printWelcomeBanner() {
        ConsoleUI.printSectionHeader("BẮT ĐẦU LƯỢT CHƠI MỚI - CHÀO MỪNG " + playerName.toUpperCase());
    }

    private void printEndSummary(String title, long finalPrize, int passedCount, String borderColor) {
        System.out.println();
        ConsoleUI.printBoxTop(borderColor);
        ConsoleUI.printBoxCentered(title, borderColor, borderColor + ConsoleUI.BOLD);
        ConsoleUI.printBoxDivider(borderColor);
        ConsoleUI.printBoxLine("Người chơi       : " + playerName, borderColor, ConsoleUI.WHITE);
        ConsoleUI.printBoxLine("Số câu vượt qua  : " + passedCount + "/15", borderColor, ConsoleUI.WHITE);
        ConsoleUI.printBoxLine("Tiền thưởng nhận : " + ConsoleUI.formatVND(finalPrize), borderColor, ConsoleUI.BRIGHT_YELLOW + ConsoleUI.BOLD);
        ConsoleUI.printBoxBottom(borderColor);
    }

    private void printMillionaireVictory(long prize) {
        System.out.println();
        ConsoleUI.printBoxTop(ConsoleUI.BRIGHT_YELLOW);
        ConsoleUI.printBoxCentered("★ ★ ★  CHÚC MỪNG! BẠN ĐÃ TRỞ THÀNH TRIỆU PHÚ!  ★ ★ ★",
                ConsoleUI.BRIGHT_YELLOW, ConsoleUI.BRIGHT_GREEN + ConsoleUI.BOLD);
        ConsoleUI.printBoxDivider(ConsoleUI.BRIGHT_YELLOW);
        ConsoleUI.printBoxCentered("Người chơi: " + playerName, ConsoleUI.BRIGHT_YELLOW, ConsoleUI.BRIGHT_WHITE);
        ConsoleUI.printBoxCentered("GIẢI THƯỞNG CAO NHẤT: " + ConsoleUI.formatVND(prize),
                ConsoleUI.BRIGHT_YELLOW, ConsoleUI.BRIGHT_YELLOW + ConsoleUI.BOLD);
        ConsoleUI.printBoxBottom(ConsoleUI.BRIGHT_YELLOW);
    }
}
