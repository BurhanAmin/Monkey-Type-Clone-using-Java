package typingtest;

import java.util.Random;

public class TextPrompt {

    private static final String[] WORD_POOL = {
        "the", "be", "to", "of", "and", "a", "in", "that", "have", "it",
        "for", "not", "on", "with", "he", "as", "you", "do", "at", "this",
        "but", "his", "by", "from", "they", "we", "say", "her", "she", "or",
        "an", "will", "my", "one", "all", "would", "there", "their", "what",
        "so", "up", "out", "if", "about", "who", "get", "which", "go", "me",
        "when", "make", "can", "like", "time", "no", "just", "him", "know",
        "take", "people", "into", "year", "your", "good", "some", "could",
        "them", "see", "other", "than", "then", "now", "look", "only", "come",
        "its", "over", "think", "also", "back", "after", "use", "two", "how",
        "our", "work", "first", "well", "way", "even", "new", "want", "because",
        "any", "these", "give", "day", "most", "us", "great", "between", "need",
        "large", "often", "hand", "high", "place", "hold", "turn", "help", "start",
        "city", "play", "small", "number", "off", "always", "move", "live", "side",
        "water", "keep", "run", "light", "every", "down", "under", "never", "same",
        "another", "while", "last", "long", "little", "own", "right", "old", "tell",
        "word", "still", "should", "home", "big", "next", "early", "eyes", "open",
        "seem", "together", "something", "leave", "mean", "stop", "without", "once",
        "might", "close", "night", "real", "life", "few", "north", "part", "across",
        "today", "during", "short", "better", "best", "however", "low", "hours"
    };

    private static final String[] MEDIUM_WORDS = {
        "program", "function", "keyboard", "display", "monitor", "project",
        "science", "network", "system", "memory", "process", "server",
        "design", "control", "public", "return", "import", "static",
        "class", "object", "method", "string", "array", "boolean",
        "integer", "double", "variable", "package", "interface", "extends"
    };

    private static final String[] HARD_WORDS = {
        "synchronize", "polymorphism", "encapsulation", "inheritance",
        "recursion", "algorithm", "complexity", "abstraction", "framework",
        "compilation", "debugging", "initialize", "authenticate", "validation",
        "performance", "architecture", "implementation", "optimization",
        "infrastructure", "documentation"
    };

    private final Difficulty difficulty;
    private final Random random;

    public enum Difficulty {
        EASY, MEDIUM, HARD
    }

    public TextPrompt(Difficulty difficulty) {
        this.difficulty = difficulty;
        this.random = new Random();
    }

    public String generatePrompt(int wordCount) {
        StringBuilder sb = new StringBuilder();
        String[] pool = getWordPool();
        for (int i = 0; i < wordCount; i++) {
            if (i > 0) sb.append(" ");
            sb.append(pool[random.nextInt(pool.length)]);
        }
        return sb.toString();
    }

    private String[] getWordPool() {
        return switch (difficulty) {
            case EASY -> WORD_POOL;
            case MEDIUM -> mergePools(WORD_POOL, MEDIUM_WORDS);
            case HARD -> mergePools(MEDIUM_WORDS, HARD_WORDS);
        };
    }

    private String[] mergePools(String[] a, String[] b) {
        String[] merged = new String[a.length + b.length];
        System.arraycopy(a, 0, merged, 0, a.length);
        System.arraycopy(b, 0, merged, a.length, b.length);
        return merged;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }
}
