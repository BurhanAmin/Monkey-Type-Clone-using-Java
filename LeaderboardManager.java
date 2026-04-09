package typingtest;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class LeaderboardManager {

    private static final String FILE_PATH = "leaderboard.dat";
    private static final int MAX_ENTRIES = 10;
    private final List<LeaderboardEntry> entries;

    public LeaderboardManager() {
        entries = new ArrayList<>();
        loadFromFile();
    }

    public void addEntry(String name, int wpm, double accuracy, int duration, String difficulty) {
        LeaderboardEntry entry = new LeaderboardEntry(name, wpm, accuracy, duration, difficulty);
        entries.add(entry);
        entries.sort(Comparator.comparingInt(LeaderboardEntry::getWpm).reversed());
        if (entries.size() > MAX_ENTRIES) {
            entries.subList(MAX_ENTRIES, entries.size()).clear();
        }
        saveToFile();
    }

    public List<LeaderboardEntry> getEntries() {
        return new ArrayList<>(entries);
    }

    public boolean isTopScore(int wpm) {
        if (entries.size() < MAX_ENTRIES) return true;
        return wpm > entries.get(entries.size() - 1).getWpm();
    }

    private void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_PATH))) {
            oos.writeObject(entries);
        } catch (IOException e) {
            System.err.println("Could not save leaderboard: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        File file = new File(FILE_PATH);
        if (!file.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            List<LeaderboardEntry> loaded = (List<LeaderboardEntry>) ois.readObject();
            entries.addAll(loaded);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Could not load leaderboard: " + e.getMessage());
        }
    }

    // -----------------------------------------------------------------------
    // Inner class: LeaderboardEntry
    // -----------------------------------------------------------------------
    public static class LeaderboardEntry implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private final String name;
        private final int wpm;
        private final double accuracy;
        private final int duration;
        private final String difficulty;
        private final String dateTime;

        public LeaderboardEntry(String name, int wpm, double accuracy, int duration, String difficulty) {
            this.name = name;
            this.wpm = wpm;
            this.accuracy = accuracy;
            this.duration = duration;
            this.difficulty = difficulty;
            this.dateTime = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd MMM, HH:mm"));
        }

        public String getName()       { return name; }
        public int    getWpm()        { return wpm; }
        public double getAccuracy()   { return accuracy; }
        public int    getDuration()   { return duration; }
        public String getDifficulty() { return difficulty; }
        public String getDateTime()   { return dateTime; }
    }
}
