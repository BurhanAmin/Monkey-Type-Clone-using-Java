package typingtest;

import javax.swing.*;
import java.awt.*;

public class AppFrame extends JFrame {

    // ── Palette (Monkeytype-inspired dark theme) ──────────────────────────
    public static final Color BG          = new Color(0x23, 0x23, 0x23);
    public static final Color SURFACE     = new Color(0x2C, 0x2C, 0x2C);
    public static final Color ACCENT      = new Color(0xE2, 0xB7, 0x14);   // gold-yellow
    public static final Color TEXT_DIM    = new Color(0x64, 0x64, 0x64);
    public static final Color TEXT_NORMAL = new Color(0xD1, 0xD0, 0xC5);
    public static final Color TEXT_WHITE  = new Color(0xFF, 0xFF, 0xFF);
    public static final Color CORRECT     = new Color(0xD1, 0xD0, 0xC5);   // light grey
    public static final Color WRONG       = new Color(0xCA, 0x4F, 0x4F);   // red
    public static final Color CURSOR_COL  = new Color(0xE2, 0xB7, 0x14);   // yellow caret

    // ── Screen names ──────────────────────────────────────────────────────
    public static final String SCREEN_HOME        = "HOME";
    public static final String SCREEN_TEST        = "TEST";
    public static final String SCREEN_RESULT      = "RESULT";
    public static final String SCREEN_LEADERBOARD = "LEADERBOARD";

    private final CardLayout cardLayout;
    private final JPanel     rootPanel;
    private final LeaderboardManager leaderboard;

    // Keep references so we can pass data between screens
    private TestScreen   testScreen;
    private ResultScreen resultScreen;

    public AppFrame() {
        super("KeyRush — Typing Speed Test");
        leaderboard = new LeaderboardManager();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 620);
        setMinimumSize(new Dimension(800, 520));
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        rootPanel  = new JPanel(cardLayout);
        rootPanel.setBackground(BG);

        // Build all screens
        HomeScreen homeScreen = new HomeScreen(this);
        testScreen   = new TestScreen(this);
        resultScreen = new ResultScreen(this);
        LeaderboardScreen lbScreen = new LeaderboardScreen(this);

        rootPanel.add(homeScreen, SCREEN_HOME);
        rootPanel.add(testScreen, SCREEN_TEST);
        rootPanel.add(resultScreen, SCREEN_RESULT);
        rootPanel.add(lbScreen, SCREEN_LEADERBOARD);

        add(rootPanel);
        showScreen(SCREEN_HOME);
    }

    // ── Navigation ────────────────────────────────────────────────────────
    public void showScreen(String name) {
        cardLayout.show(rootPanel, name);
        // Give focus to the test panel so key listeners fire immediately
        if (name.equals(SCREEN_TEST)) {
            testScreen.requestFocusInWindow();
        }
    }

    public void startTest(int durationSeconds, TextPrompt.Difficulty difficulty) {
        testScreen = new TestScreen(this);
        rootPanel.add(testScreen, SCREEN_TEST);
        testScreen.configure(durationSeconds, difficulty);
        showScreen(SCREEN_TEST);
        testScreen.requestFocusInWindow();
    }

    public void showResult(int wpm, int rawWpm, double accuracy,
                           int correct, int incorrect, int duration,
                           TextPrompt.Difficulty difficulty) {
        resultScreen = new ResultScreen(this);
        rootPanel.add(resultScreen, SCREEN_RESULT);
        resultScreen.populate(wpm, rawWpm, accuracy, correct, incorrect, duration, difficulty);
        showScreen(SCREEN_RESULT);
    }

    public void refreshLeaderboard() {
        LeaderboardScreen lbScreen = new LeaderboardScreen(this);
        rootPanel.add(lbScreen, SCREEN_LEADERBOARD);
        showScreen(SCREEN_LEADERBOARD);
    }

    public LeaderboardManager getLeaderboard() { return leaderboard; }
}
