package typingtest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class TestScreen extends JPanel implements KeyListener {

    // ── State ────────────────────────────────────────────────────────────
    private String           prompt          = "";
    private int              cursorPos       = 0;     // index in prompt
    private boolean[]        correctness;             // per-char: null=untyped, true/false
    private Boolean[]        typed;

    private int              totalDuration   = 60;
    private int              timeLeft        = 60;
    private boolean          started         = false;
    private boolean          finished        = false;

    private TextPrompt.Difficulty difficulty = TextPrompt.Difficulty.EASY;

    private final ScoreCalculator calculator;
    private final AppFrame        frame;
    private Timer                 countdownTimer;

    // ── UI Components ────────────────────────────────────────────────────
    private JLabel   timerLabel;
    private JLabel   wpmLabel;
    private JLabel   accuracyLabel;
    private JPanel   textDisplayPanel;
    private JLabel   hintLabel;

    // Cursor blink
    private boolean  caretVisible = true;
    private Timer    caretTimer;

    public TestScreen(AppFrame frame) {
        this.frame      = frame;
        this.calculator = new ScoreCalculator();
        setBackground(AppFrame.BG);
        setLayout(new BorderLayout());
        setFocusable(true);
        addKeyListener(this);
        buildUI();
    }

    public void configure(int duration, TextPrompt.Difficulty diff) {
        this.totalDuration = duration;
        this.timeLeft      = duration;
        this.difficulty    = diff;
        this.started       = false;
        this.finished      = false;
        this.cursorPos     = 0;
        this.calculator.reset();

        TextPrompt tp = new TextPrompt(diff);
        // Generate enough words to last the whole test
        int wordCount = (int)(duration * 2.5);
        prompt = tp.generatePrompt(Math.max(wordCount, 80));

        typed        = new Boolean[prompt.length()];
        correctness  = new boolean[prompt.length()];

        timerLabel.setText(String.valueOf(timeLeft));
        wpmLabel.setText("wpm: -");
        accuracyLabel.setText("acc: -");
        hintLabel.setText("start typing to begin…");

        refreshTextDisplay();
        caretVisible = true;
    }

    // ── UI Construction ──────────────────────────────────────────────────

    private void buildUI() {

        // ── Top bar ───────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(AppFrame.BG);
        topBar.setBorder(new EmptyBorder(18, 40, 10, 40));

        JLabel logo = new JLabel("KeyRush");
        logo.setFont(new Font("Monospaced", Font.BOLD, 18));
        logo.setForeground(AppFrame.ACCENT);

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 24, 0));
        statsPanel.setBackground(AppFrame.BG);

        wpmLabel      = statLabel("wpm: -");
        accuracyLabel = statLabel("acc: -");
        statsPanel.add(wpmLabel);
        statsPanel.add(accuracyLabel);

        topBar.add(logo, BorderLayout.WEST);
        topBar.add(statsPanel, BorderLayout.EAST);

        // ── Center ────────────────────────────────────────────────────────
        JPanel center = new JPanel();
        center.setBackground(AppFrame.BG);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(new EmptyBorder(20, 60, 20, 60));

        // Timer
        timerLabel = new JLabel("60");
        timerLabel.setFont(new Font("Monospaced", Font.BOLD, 52));
        timerLabel.setForeground(AppFrame.ACCENT);
        timerLabel.setAlignmentX(CENTER_ALIGNMENT);

        // Text display area (custom-painted)
        textDisplayPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawTypingText((Graphics2D) g);
            }
        };
        textDisplayPanel.setBackground(AppFrame.BG);
        textDisplayPanel.setPreferredSize(new Dimension(800, 130));
        textDisplayPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        textDisplayPanel.setAlignmentX(CENTER_ALIGNMENT);

        // Hint label
        hintLabel = new JLabel("start typing to begin…");
        hintLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        hintLabel.setForeground(AppFrame.TEXT_DIM);
        hintLabel.setAlignmentX(CENTER_ALIGNMENT);

        // Restart button
        JButton restartBtn = new JButton("↺  restart");
        restartBtn.setFont(new Font("Monospaced", Font.PLAIN, 12));
        restartBtn.setForeground(AppFrame.TEXT_DIM);
        restartBtn.setBackground(AppFrame.BG);
        restartBtn.setBorderPainted(false);
        restartBtn.setFocusPainted(false);
        restartBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        restartBtn.setAlignmentX(CENTER_ALIGNMENT);
        restartBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { restartBtn.setForeground(AppFrame.ACCENT); }
            public void mouseExited(MouseEvent e)  { restartBtn.setForeground(AppFrame.TEXT_DIM); }
        });
        restartBtn.addActionListener(e -> {
            stopTimers();
            frame.startTest(totalDuration, difficulty);
        });

        center.add(timerLabel);
        center.add(Box.createVerticalStrut(30));
        center.add(textDisplayPanel);
        center.add(Box.createVerticalStrut(16));
        center.add(hintLabel);
        center.add(Box.createVerticalStrut(14));
        center.add(restartBtn);

        // ── Bottom nav ────────────────────────────────────────────────────
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomBar.setBackground(AppFrame.BG);
        bottomBar.setBorder(new EmptyBorder(0, 40, 14, 0));

        JButton homeBtn = new JButton("← home");
        homeBtn.setFont(new Font("Monospaced", Font.PLAIN, 12));
        homeBtn.setForeground(AppFrame.TEXT_DIM);
        homeBtn.setBackground(AppFrame.BG);
        homeBtn.setBorderPainted(false);
        homeBtn.setFocusPainted(false);
        homeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        homeBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { homeBtn.setForeground(AppFrame.ACCENT); }
            public void mouseExited(MouseEvent e)  { homeBtn.setForeground(AppFrame.TEXT_DIM); }
        });
        homeBtn.addActionListener(e -> {
            stopTimers();
            frame.showScreen(AppFrame.SCREEN_HOME);
        });
        bottomBar.add(homeBtn);

        add(topBar,    BorderLayout.NORTH);
        add(center,    BorderLayout.CENTER);
        add(bottomBar, BorderLayout.SOUTH);

        // ── Caret blink timer ─────────────────────────────────────────────
        caretTimer = new Timer(530, e -> {
            caretVisible = !caretVisible;
            textDisplayPanel.repaint();
        });
        caretTimer.start();
    }

    // ── Text rendering ───────────────────────────────────────────────────

    private static final int LINE_HEIGHT = 38;
    private static final int FONT_SIZE   = 22;
    private static final int MAX_LINES   = 3;

    /**
     * Renders the prompt with per-character coloring.
     * Only shows 3 lines at a time; scrolls when the cursor moves past line 1.
     */
    private void drawTypingText(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        Font font = new Font("Monospaced", Font.PLAIN, FONT_SIZE);
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();

        int panelWidth = textDisplayPanel.getWidth();
        int charWidth  = fm.charWidth('a');
        int charsPerLine = Math.max(1, (panelWidth - 20) / charWidth);

        // Determine which line the cursor is on
        int cursorLine = cursorPos / charsPerLine;
        int startLine  = Math.max(0, cursorLine - 1);     // keep cursor on line 1 or 2

        int x0 = 10;
        int y0 = fm.getAscent() + 8;

        for (int line = 0; line < MAX_LINES; line++) {
            int lineIndex = startLine + line;
            int startChar = lineIndex * charsPerLine;
            int endChar   = Math.min(startChar + charsPerLine, prompt.length());

            if (startChar >= prompt.length()) break;

            int x = x0;
            int y = y0 + line * LINE_HEIGHT;

            for (int i = startChar; i < endChar; i++) {
                char c = prompt.charAt(i);

                // Determine color
                Color color;
                if (i < cursorPos) {
                    // Already typed
                    if (typed[i] != null) {
                        color = typed[i] ? AppFrame.CORRECT : AppFrame.WRONG;
                    } else {
                        color = AppFrame.TEXT_DIM;
                    }
                } else {
                    color = AppFrame.TEXT_DIM;   // not yet typed
                }

                // Draw wrong-character background highlight
                if (typed[i] != null && !typed[i]) {
                    g2.setColor(new Color(0xCA, 0x4F, 0x4F, 60));
                    g2.fillRect(x, y - fm.getAscent(), charWidth, LINE_HEIGHT - 4);
                }

                // Draw cursor (caret)
                if (i == cursorPos && caretVisible && !finished) {
                    g2.setColor(AppFrame.CURSOR_COL);
                    g2.fillRect(x, y - fm.getAscent() + 2, 2, fm.getAscent() + fm.getDescent() - 4);
                }

                g2.setColor(color);
                g2.drawString(String.valueOf(c), x, y);
                x += charWidth;
            }
        }
    }

    private void refreshTextDisplay() {
        SwingUtilities.invokeLater(() -> textDisplayPanel.repaint());
    }

    // ── Timer logic ──────────────────────────────────────────────────────

    private void startCountdown() {
        countdownTimer = new Timer(1000, e -> {
            timeLeft--;
            timerLabel.setText(String.valueOf(timeLeft));

            // Change color as time runs low
            if (timeLeft <= 10) {
                timerLabel.setForeground(AppFrame.WRONG);
            } else if (timeLeft <= 20) {
                timerLabel.setForeground(new Color(0xE8, 0x9A, 0x14));
            }

            // Live stats update
            long elapsed = totalDuration - timeLeft;
            int  wpm     = calculator.calculateWPM(elapsed);
            double acc   = calculator.calculateAccuracy();
            wpmLabel.setText("wpm: " + wpm);
            accuracyLabel.setText(String.format("acc: %.0f%%", acc));

            if (timeLeft <= 0) {
                finishTest();
            }
        });
        countdownTimer.start();
    }

    private void stopTimers() {
        if (countdownTimer != null) countdownTimer.stop();
        if (caretTimer     != null) caretTimer.stop();
    }

    private void finishTest() {
        finished = true;
        stopTimers();
        caretVisible = false;
        textDisplayPanel.repaint();

        long elapsed  = totalDuration - Math.max(timeLeft, 0);
        int  wpm      = calculator.calculateWPM(elapsed > 0 ? elapsed : totalDuration);
        int  rawWpm   = calculator.calculateRawWPM(elapsed > 0 ? elapsed : totalDuration);
        double acc    = calculator.calculateAccuracy();

        frame.showResult(wpm, rawWpm, acc,
                calculator.getCorrectKeystrokes(),
                calculator.getIncorrectKeystrokes(),
                totalDuration, difficulty);
    }

    // ── KeyListener ──────────────────────────────────────────────────────

    @Override
    public void keyTyped(KeyEvent e) {
        if (finished) return;
        char c = e.getKeyChar();

        // Ignore control chars except printable ones
        if (c == KeyEvent.CHAR_UNDEFINED) return;
        if (c < 32 || c == 127) return; // filter Backspace here (handled in keyPressed)

        if (!started) {
            started = true;
            hintLabel.setText("");
            startCountdown();
        }

        if (cursorPos >= prompt.length()) return;

        boolean correct = (c == prompt.charAt(cursorPos));
        typed[cursorPos]       = correct;
        correctness[cursorPos] = correct;
        calculator.recordKeystroke(correct);

        cursorPos++;

        // Count words completed
        int words = countWordsCompleted();
        calculator.setWordsTyped(words);

        refreshTextDisplay();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (finished) return;

        if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE && cursorPos > 0) {
            cursorPos--;
            typed[cursorPos]       = null;
            correctness[cursorPos] = false;
            refreshTextDisplay();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    // ── Helpers ──────────────────────────────────────────────────────────

    private int countWordsCompleted() {
        String typed = prompt.substring(0, cursorPos);
        String[] words = typed.split(" ");
        // Last "word" only counts if a space follows it
        if (cursorPos < prompt.length() && prompt.charAt(cursorPos - 1) == ' ') {
            return words.length;
        }
        return Math.max(0, words.length - 1);
    }

    private JLabel statLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Monospaced", Font.PLAIN, 14));
        l.setForeground(AppFrame.TEXT_DIM);
        return l;
    }
}
