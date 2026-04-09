package typingtest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ResultScreen extends JPanel {

    private final AppFrame frame;

    public ResultScreen(AppFrame frame) {
        this.frame = frame;
        setBackground(AppFrame.BG);
        setLayout(new GridBagLayout());
    }

    public void populate(int wpm, int rawWpm, double accuracy,
                         int correct, int incorrect, int duration,
                         TextPrompt.Difficulty difficulty) {
        removeAll();

        JPanel card = new JPanel();
        card.setBackground(AppFrame.SURFACE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(36, 56, 36, 56));

        // ── Title ─────────────────────────────────────────────────────────
        JLabel title = label("test complete", 15, Font.PLAIN, AppFrame.TEXT_DIM);
        title.setAlignmentX(CENTER_ALIGNMENT);

        // ── WPM (hero stat) ───────────────────────────────────────────────
        JLabel wpmVal = label(String.valueOf(wpm), 72, Font.BOLD, AppFrame.ACCENT);
        wpmVal.setAlignmentX(CENTER_ALIGNMENT);

        JLabel wpmSub = label("wpm", 13, Font.PLAIN, AppFrame.TEXT_DIM);
        wpmSub.setAlignmentX(CENTER_ALIGNMENT);

        // ── Stats row ─────────────────────────────────────────────────────
        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 32, 0));
        statsRow.setBackground(AppFrame.SURFACE);
        statsRow.setAlignmentX(CENTER_ALIGNMENT);

        statsRow.add(statBox("accuracy", String.format("%.1f%%", accuracy)));
        statsRow.add(statBox("raw wpm",  String.valueOf(rawWpm)));
        statsRow.add(statBox("correct",  String.valueOf(correct)));
        statsRow.add(statBox("errors",   String.valueOf(incorrect)));
        statsRow.add(statBox("time",     duration + "s"));
        statsRow.add(statBox("mode",     difficulty.name().toLowerCase()));

        // ── Name input + save ─────────────────────────────────────────────
        JLabel saveLabel = label("save to leaderboard", 12, Font.PLAIN, AppFrame.TEXT_DIM);
        saveLabel.setAlignmentX(CENTER_ALIGNMENT);

        JTextField nameField = new JTextField("your name");
        nameField.setFont(new Font("Monospaced", Font.PLAIN, 14));
        nameField.setForeground(AppFrame.TEXT_DIM);
        nameField.setBackground(AppFrame.BG);
        nameField.setCaretColor(AppFrame.ACCENT);
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppFrame.TEXT_DIM, 1),
                new EmptyBorder(6, 10, 6, 10)
        ));
        nameField.setMaximumSize(new Dimension(240, 38));
        nameField.setAlignmentX(CENTER_ALIGNMENT);
        nameField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (nameField.getText().equals("your name")) {
                    nameField.setText("");
                    nameField.setForeground(AppFrame.TEXT_NORMAL);
                }
            }
        });

        JButton saveBtn = styledBtn("save score", AppFrame.ACCENT, AppFrame.BG);
        saveBtn.setAlignmentX(CENTER_ALIGNMENT);
        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty() || name.equals("your name")) name = "anonymous";
            frame.getLeaderboard().addEntry(name, wpm, accuracy, duration, difficulty.name());
            frame.refreshLeaderboard();
        });

        // ── Action buttons ────────────────────────────────────────────────
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        btnRow.setBackground(AppFrame.SURFACE);
        btnRow.setAlignmentX(CENTER_ALIGNMENT);

        JButton retryBtn = styledBtn("↺  retry", AppFrame.BG, AppFrame.TEXT_NORMAL);
        retryBtn.setBorder(BorderFactory.createLineBorder(AppFrame.TEXT_DIM, 1));
        retryBtn.addActionListener(e -> frame.startTest(duration, difficulty));

        JButton homeBtn = styledBtn("⌂  home", AppFrame.BG, AppFrame.TEXT_DIM);
        homeBtn.setBorder(BorderFactory.createLineBorder(new Color(0x44,0x44,0x44), 1));
        homeBtn.addActionListener(e -> frame.showScreen(AppFrame.SCREEN_HOME));

        JButton lbBtn = styledBtn("leaderboard →", AppFrame.BG, AppFrame.TEXT_DIM);
        lbBtn.setBorder(BorderFactory.createLineBorder(new Color(0x44,0x44,0x44), 1));
        lbBtn.addActionListener(e -> frame.refreshLeaderboard());

        btnRow.add(retryBtn);
        btnRow.add(homeBtn);
        btnRow.add(lbBtn);

        // ── Assemble ──────────────────────────────────────────────────────
        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(wpmVal);
        card.add(wpmSub);
        card.add(Box.createVerticalStrut(24));
        card.add(statsRow);
        card.add(Box.createVerticalStrut(28));
        card.add(saveLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(nameField);
        card.add(Box.createVerticalStrut(10));
        card.add(saveBtn);
        card.add(Box.createVerticalStrut(20));
        card.add(btnRow);

        add(card);
        revalidate();
        repaint();
    }

    // ── Helpers ──────────────────────────────────────────────────────────

    private JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Monospaced", style, size));
        l.setForeground(color);
        return l;
    }

    private JPanel statBox(String title, String value) {
        JPanel box = new JPanel();
        box.setBackground(AppFrame.BG);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(new EmptyBorder(10, 16, 10, 16));

        JLabel val = new JLabel(value);
        val.setFont(new Font("Monospaced", Font.BOLD, 22));
        val.setForeground(AppFrame.TEXT_NORMAL);
        val.setAlignmentX(CENTER_ALIGNMENT);

        JLabel ttl = new JLabel(title);
        ttl.setFont(new Font("Monospaced", Font.PLAIN, 11));
        ttl.setForeground(AppFrame.TEXT_DIM);
        ttl.setAlignmentX(CENTER_ALIGNMENT);

        box.add(val);
        box.add(ttl);
        return box;
    }

    private JButton styledBtn(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Monospaced", Font.PLAIN, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 38));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setForeground(AppFrame.ACCENT); }
            public void mouseExited(MouseEvent e)  { btn.setForeground(fg); }
        });
        return btn;
    }
}
