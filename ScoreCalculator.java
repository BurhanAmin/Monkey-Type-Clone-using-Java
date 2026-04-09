package typingtest;

public class ScoreCalculator {

    private int totalKeystrokes;
    private int correctKeystrokes;
    private int incorrectKeystrokes;
    private int wordsTyped;

    public ScoreCalculator() {
        reset();
    }

    public void reset() {
        totalKeystrokes = 0;
        correctKeystrokes = 0;
        incorrectKeystrokes = 0;
        wordsTyped = 0;
    }

    public void recordKeystroke(boolean correct) {
        totalKeystrokes++;
        if (correct) {
            correctKeystrokes++;
        } else {
            incorrectKeystrokes++;
        }
    }

    public void setWordsTyped(int count) {
        this.wordsTyped = count;
    }

    /**
     * WPM = (correct characters / 5) / minutes elapsed
     */
    public int calculateWPM(long elapsedSeconds) {
        if (elapsedSeconds <= 0) return 0;
        double minutes = elapsedSeconds / 60.0;
        double wpm = (correctKeystrokes / 5.0) / minutes;
        return (int) Math.round(wpm);
    }

    /**
     * Raw WPM = (total characters / 5) / minutes — no error penalty
     */
    public int calculateRawWPM(long elapsedSeconds) {
        if (elapsedSeconds <= 0) return 0;
        double minutes = elapsedSeconds / 60.0;
        double wpm = (totalKeystrokes / 5.0) / minutes;
        return (int) Math.round(wpm);
    }

    public double calculateAccuracy() {
        if (totalKeystrokes == 0) return 100.0;
        return (correctKeystrokes / (double) totalKeystrokes) * 100.0;
    }

    public int getTotalKeystrokes() { return totalKeystrokes; }
    public int getCorrectKeystrokes() { return correctKeystrokes; }
    public int getIncorrectKeystrokes() { return incorrectKeystrokes; }
    public int getWordsTyped() { return wordsTyped; }
}
