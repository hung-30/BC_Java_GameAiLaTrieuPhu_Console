public class Question {
    private final int level;
    private final String content;
    private final String[] options;
    private final char correctAnswer;

    public Question(int level, String content, String[] options, char correctAnswer) {
        this.level = level;
        this.content = content;
        this.options = options;
        this.correctAnswer = Character.toUpperCase(correctAnswer);
    }

    public int getLevel() {
        return level;
    }

    public String getContent() {
        return content;
    }

    public String[] getOptions() {
        return options;
    }

    public char getCorrectAnswer() {
        return correctAnswer;
    }

    public int getCorrectIndex() {
        return correctAnswer - 'A';
    }

    public String getCorrectOptionText() {
        return options[getCorrectIndex()];
    }

    public boolean isCorrect(char answer) {
        return Character.toUpperCase(answer) == this.correctAnswer;
    }
}