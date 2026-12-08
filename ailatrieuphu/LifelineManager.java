import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class LifelineManager {
    private boolean used5050 = false;
    private boolean usedPhone = false;
    private boolean usedAudience = false;
    private boolean usedWiseMen = false;
    private final Random random = new Random();

    public boolean isUsed5050() { return used5050; }
    public boolean isUsedPhone() { return usedPhone; }
    public boolean isUsedAudience() { return usedAudience; }
    public boolean isUsedWiseMen() { return usedWiseMen; }

    public boolean hasAnyAvailable(int currentLevel) {
        boolean basicAvailable = !used5050 || !usedPhone || !usedAudience;
        boolean wiseMenAvailable = (currentLevel >= 6) && !usedWiseMen;
        return basicAvailable || wiseMenAvailable;
    }

    public String getCompactStatus(int currentLevel) {
        String s1 = used5050 ? ConsoleUI.DIM + "[50:50: Đã dùng]" + ConsoleUI.RESET : ConsoleUI.BRIGHT_GREEN + "[50:50]" + ConsoleUI.RESET;
        String s2 = usedPhone ? ConsoleUI.DIM + "[Gọi điện: Đã dùng]" + ConsoleUI.RESET : ConsoleUI.BRIGHT_GREEN + "[Gọi điện]" + ConsoleUI.RESET;
        String s3 = usedAudience ? ConsoleUI.DIM + "[Khán giả: Đã dùng]" + ConsoleUI.RESET : ConsoleUI.BRIGHT_GREEN + "[Khán giả]" + ConsoleUI.RESET;
        String s4;
        if (currentLevel < 6) {
            s4 = ConsoleUI.YELLOW + "[Thông thái: Khóa]" + ConsoleUI.RESET;
        } else if (usedWiseMen) {
            s4 = ConsoleUI.DIM + "[Thông thái: Đã dùng]" + ConsoleUI.RESET;
        } else {
            s4 = ConsoleUI.BRIGHT_GREEN + "[Thông thái]" + ConsoleUI.RESET;
        }
        return s1 + " " + s2 + " " + s3 + " " + s4;
    }

    public void displayMenu(int currentLevel) {
        System.out.println();
        ConsoleUI.printBoxTop(ConsoleUI.PURPLE);
        ConsoleUI.printBoxCentered("CHỌN QUYỀN TRỢ GIÚP", ConsoleUI.PURPLE, ConsoleUI.BRIGHT_YELLOW + ConsoleUI.BOLD);
        ConsoleUI.printBoxDivider(ConsoleUI.PURPLE);
        ConsoleUI.printBoxLine("1. 50:50 (Loại bỏ 2 đáp án sai)               " + formatStatus(used5050, true), ConsoleUI.PURPLE, ConsoleUI.WHITE);
        ConsoleUI.printBoxLine("2. Gọi điện thoại cho người thân              " + formatStatus(usedPhone, true), ConsoleUI.PURPLE, ConsoleUI.WHITE);
        ConsoleUI.printBoxLine("3. Hỏi ý kiến khán giả trường quay            " + formatStatus(usedAudience, true), ConsoleUI.PURPLE, ConsoleUI.WHITE);
        if (currentLevel >= 6) {
            ConsoleUI.printBoxLine("4. Hỏi ý kiến các nhà thông thái              " + formatStatus(usedWiseMen, true), ConsoleUI.PURPLE, ConsoleUI.WHITE);
        } else {
            ConsoleUI.printBoxLine("4. Hỏi ý kiến các nhà thông thái              " + ConsoleUI.YELLOW + "[Mở khóa từ câu 6]" + ConsoleUI.RESET, ConsoleUI.PURPLE, ConsoleUI.DIM);
        }
        ConsoleUI.printBoxLine("0. Quay lại trả lời câu hỏi", ConsoleUI.PURPLE, ConsoleUI.CYAN);
        ConsoleUI.printBoxBottom(ConsoleUI.PURPLE);
    }

    private String formatStatus(boolean used, boolean unlocked) {
        if (!unlocked) return ConsoleUI.YELLOW + "[Khóa]" + ConsoleUI.RESET;
        return used ? ConsoleUI.RED + "[ĐÃ DÙNG]" + ConsoleUI.RESET : ConsoleUI.BRIGHT_GREEN + "[CÒN]" + ConsoleUI.RESET;
    }

    public void use5050(Question question, Set<Integer> eliminated) {
        if (used5050) {
            System.out.println(ConsoleUI.RED + ">> Bạn đã sử dụng quyền 50:50 rồi!" + ConsoleUI.RESET);
            return;
        }
        used5050 = true;

        List<Integer> wrongIndices = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (i != question.getCorrectIndex() && !eliminated.contains(i)) {
                wrongIndices.add(i);
            }
        }
        Collections.shuffle(wrongIndices);
        eliminated.add(wrongIndices.get(0));
        eliminated.add(wrongIndices.get(1));

        char removed1 = (char) ('A' + wrongIndices.get(0));
        char removed2 = (char) ('A' + wrongIndices.get(1));
        System.out.println(ConsoleUI.BRIGHT_YELLOW + "\n>> [50:50] Máy tính đang loại bỏ 2 phương án sai..." + ConsoleUI.RESET);
        ConsoleUI.pause(500);
        System.out.println(ConsoleUI.BRIGHT_GREEN + ">> Đã loại bỏ đáp án " + removed1 + " và " + removed2 + "." + ConsoleUI.RESET);
    }

    public void usePhoneAFriend(Question question, Set<Integer> eliminated) {
        if (usedPhone) {
            System.out.println(ConsoleUI.RED + ">> Bạn đã sử dụng quyền Gọi điện thoại cho người thân rồi!" + ConsoleUI.RESET);
            return;
        }
        usedPhone = true;

        double accuracy = getAccuracyByLevel(question.getLevel(), 0.85, 0.72, 0.60);
        int chosenIndex = pickSimulatedAnswer(question, eliminated, accuracy);
        char chosenChar = (char) ('A' + chosenIndex);
        int confidence = 65 + random.nextInt(31);

        System.out.println(ConsoleUI.BRIGHT_CYAN + "\n>> Đang kết nối cuộc gọi tới người thân..." + ConsoleUI.RESET);
        ConsoleUI.pause(600);
        ConsoleUI.printBoxTop(ConsoleUI.BRIGHT_CYAN);
        ConsoleUI.printBoxLine("GỌI ĐIỆN THOẠI CHO NGƯỜI THÂN", ConsoleUI.BRIGHT_CYAN, ConsoleUI.BRIGHT_YELLOW + ConsoleUI.BOLD);
        ConsoleUI.printBoxLine("\"Alo! Với câu hỏi này, mình chắc khoảng " + confidence
                + "% đáp án đúng là " + chosenChar + " (" + question.getOptions()[chosenIndex] + ")!\"",
                ConsoleUI.BRIGHT_CYAN, ConsoleUI.BRIGHT_WHITE);
        ConsoleUI.printBoxBottom(ConsoleUI.BRIGHT_CYAN);
    }

    public void useAudiencePoll(Question question, Set<Integer> eliminated) {
        if (usedAudience) {
            System.out.println(ConsoleUI.RED + ">> Bạn đã sử dụng quyền Hỏi ý kiến khán giả rồi!" + ConsoleUI.RESET);
            return;
        }
        usedAudience = true;

        int[] percents = new int[4];
        List<Integer> remaining = getRemainingIndices(eliminated);
        int correctIdx = question.getCorrectIndex();

        int minCorrectPct = question.getLevel() <= 5 ? 55 : (question.getLevel() <= 10 ? 42 : 32);
        int correctPct = minCorrectPct + random.nextInt(25);
        if (remaining.size() == 2) {
            correctPct = Math.min(85, correctPct + 10);
        }
        percents[correctIdx] = correctPct;

        int leftover = 100 - correctPct;
        List<Integer> wrongRemaining = new ArrayList<>();
        for (int idx : remaining) {
            if (idx != correctIdx) {
                wrongRemaining.add(idx);
            }
        }

        for (int i = 0; i < wrongRemaining.size(); i++) {
            int idx = wrongRemaining.get(i);
            if (i == wrongRemaining.size() - 1) {
                percents[idx] = leftover;
            } else {
                int share = (leftover > 0) ? random.nextInt(leftover + 1) : 0;
                percents[idx] = share;
                leftover -= share;
            }
        }

        System.out.println(ConsoleUI.BRIGHT_CYAN + "\n>> Khán giả trường quay đang bấm máy bình chọn..." + ConsoleUI.RESET);
        ConsoleUI.pause(600);
        ConsoleUI.printBoxTop(ConsoleUI.BRIGHT_CYAN);
        ConsoleUI.printBoxCentered("KẾT QUẢ BÌNH CHỌN CỦA KHÁN GIẢ", ConsoleUI.BRIGHT_CYAN, ConsoleUI.BRIGHT_YELLOW + ConsoleUI.BOLD);
        ConsoleUI.printBoxDivider(ConsoleUI.BRIGHT_CYAN);
        for (int i = 0; i < 4; i++) {
            char label = (char) ('A' + i);
            String bar = buildBar(percents[i]);
            String barColor = (percents[i] >= 40) ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.YELLOW;
            String line = String.format("  %c │ %3d%% │ %s%s%s", label, percents[i], barColor, bar, ConsoleUI.RESET);
            ConsoleUI.printBoxLine(line, ConsoleUI.BRIGHT_CYAN, ConsoleUI.WHITE);
        }
        ConsoleUI.printBoxBottom(ConsoleUI.BRIGHT_CYAN);
    }

    public void useWiseMen(Question question, Set<Integer> eliminated, int currentLevel) {
        if (currentLevel < 6) {
            System.out.println(ConsoleUI.YELLOW + ">> Quyền Hỏi ý kiến các nhà thông thái chỉ mở khóa từ câu số 6!" + ConsoleUI.RESET);
            return;
        }
        if (usedWiseMen) {
            System.out.println(ConsoleUI.RED + ">> Bạn đã sử dụng quyền Hỏi ý kiến các nhà thông thái rồi!" + ConsoleUI.RESET);
            return;
        }
        usedWiseMen = true;

        System.out.println(ConsoleUI.BRIGHT_CYAN + "\n>> Đang xin ý kiến từ tổ tư vấn tại chỗ..." + ConsoleUI.RESET);
        ConsoleUI.pause(600);
        ConsoleUI.printBoxTop(ConsoleUI.BRIGHT_CYAN);
        ConsoleUI.printBoxCentered("TƯ VẤN TỪ CÁC NHÀ THÔNG THÁI", ConsoleUI.BRIGHT_CYAN, ConsoleUI.BRIGHT_YELLOW + ConsoleUI.BOLD);
        ConsoleUI.printBoxDivider(ConsoleUI.BRIGHT_CYAN);
        double baseAcc = getAccuracyByLevel(question.getLevel(), 0.90, 0.85, 0.78);
        for (int i = 1; i <= 3; i++) {
            int pick = pickSimulatedAnswer(question, eliminated, baseAcc);
            char c = (char) ('A' + pick);
            ConsoleUI.printBoxLine("Nhà thông thái #" + i + ": Khuyên chọn "
                    + c + " (" + question.getOptions()[pick] + ")",
                    ConsoleUI.BRIGHT_CYAN, ConsoleUI.BRIGHT_WHITE);
        }
        ConsoleUI.printBoxBottom(ConsoleUI.BRIGHT_CYAN);
    }

    private double getAccuracyByLevel(int level, double easy, double medium, double hard) {
        if (level <= 5) return easy;
        if (level <= 10) return medium;
        return hard;
    }

    private int pickSimulatedAnswer(Question question, Set<Integer> eliminated, double accuracy) {
        if (random.nextDouble() <= accuracy) {
            return question.getCorrectIndex();
        }
        List<Integer> wrongRemaining = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (i != question.getCorrectIndex() && !eliminated.contains(i)) {
                wrongRemaining.add(i);
            }
        }
        return wrongRemaining.get(random.nextInt(wrongRemaining.size()));
    }

    private List<Integer> getRemainingIndices(Set<Integer> eliminated) {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (!eliminated.contains(i)) {
                list.add(i);
            }
        }
        return list;
    }

    private String buildBar(int percent) {
        int blocks = Math.max(0, Math.min(25, percent / 4));
        return "█".repeat(blocks) + "░".repeat(25 - blocks);
    }
}
