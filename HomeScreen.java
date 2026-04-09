package typingtest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class HomeScreen extends JPanel {

    private int selectedDuration = 60;
    private TextPrompt.Difficulty selectedDifficulty = TextPrompt.Difficulty.EASY;

    private final ButtonGroup durationGroup = new ButtonGroup();
    private final ButtonGroup diffGroup     = new ButtonGroup();

    public HomeScreen(AppFrame frame) {
        setBackground(AppFrame.BG);
        setLayout(new GridBagLayout());

        JPanel card = new JPanel();
        card.setBackground(AppFrame.SURFACE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(40, 60, 40, 60));

        // ── Logo ──────────────────────────────────────────────────────────
        JLabel logo = styledLabel("KeyRush", 42, Font.BOLD, AppFrame.ACCENT);
        logo.setAlignmentX(CENTER_ALIGNMENT);

        JLabel tagline = styledLabel("how fast are your fingers?", 13, Font.PLAIN, AppFrame.TEXT_DIM);
        tagline.setAlignmentX(CENTER_ALIGNMENT);

        // ── Time selector ─────────────────────────────────────────────────
        JLabel timeLabel = styledLabel("TIME", 11, Font.BOLD, AppFrame.TEXT_DIM);
        timeLabel.setAlignmentX(CENTER_ALIGNMENT);

        JPanel timeBtns = pillRow(
                new String[]{"15s", "30s", "60s", "120s"},
                new int[]{15, 30, 60, 120},
                durationGroup,
                (val) -> selectedDuration = val,
                60
        );
        timeBtns.setAlignmentX(CENTER_ALIGNMENT);

        // ── Difficulty selector ───────────────────────────────────────────
        JLabel diffLabel = styledLabel("DIFFICULTY", 11, Font.BOLD, AppFrame.TEXT_DIM);
        diffLabel.setAlignmentX(CENTER_ALIGNMENT);

        JPanel diffBtns = pillRow(
                new String[]{"easy", "medium", "hard"},
                new int[]{0, 1, 2},
                diffGroup,
                (val) -> selectedDifficulty = TextPrompt.Difficulty.values()[val],
                0
        );
        diffBtns.setAlignmentX(CENTER_ALIGNMENT);

        // ── Start button ──────────────────────────────────────────────────
        JButton startBtn = new JButton("start typing");
        startBtn.setAlignmentX(CENTER_ALIGNMENT);
        startBtn.setFont(new Font("Monospaced", Font.BOLD, 15));
        startBtn.setBackground(AppFrame.ACCENT);
        startBtn.setForeground(AppFrame.BG);
        startBtn.setFocusPainted(false);
        startBtn.setBorderPainted(false);
        startBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        startBtn.setMaximumSize(new Dimension(220, 46));
        startBtn.setPreferredSize(new Dimension(220, 46));
        startBtn.addActionListener(e -> frame.startTest(selectedDuration, selectedDifficulty));

        // ── Leaderboard link ──────────────────────────────────────────────
        JButton lbBtn = new JButton("view leaderboard →");
        lbBtn.setAlignmentX(CENTER_ALIGNMENT);
        lbBtn.setFont(new Font("Monospaced", Font.PLAIN, 12));
        lbBtn.setForeground(AppFrame.TEXT_DIM);
        lbBtn.setBackground(AppFrame.SURFACE);
        lbBtn.setBorderPainted(false);
        lbBtn.setFocusPainted(false);
        lbBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lbBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { lbBtn.setForeground(AppFrame.ACCENT); }
            public void mouseExited(MouseEvent e)  { lbBtn.setForeground(AppFrame.TEXT_DIM); }
        });
        lbBtn.addActionListener(e -> frame.refreshLeaderboard());

        // ── Assemble ──────────────────────────────────────────────────────
        card.add(logo);
        card.add(Box.createVerticalStrut(4));
        card.add(tagline);
        card.add(Box.createVerticalStrut(36));
        card.add(timeLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(timeBtns);
        card.add(Box.createVerticalStrut(28));
        card.add(diffLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(diffBtns);
        card.add(Box.createVerticalStrut(36));
        card.add(startBtn);
        card.add(Box.createVerticalStrut(16));
        card.add(lbBtn);

        add(card);
    }

    // ── Helpers ──────────────────────────────────────────────────────────

    private JLabel styledLabel(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Monospaced", style, size));
        l.setForeground(color);
        return l;
    }

    @FunctionalInterface
    interface IntConsumer { void accept(int val); }

    private JPanel pillRow(String[] labels, int[] values,
                           ButtonGroup group, IntConsumer onSelect, int defaultValue) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        panel.setBackground(AppFrame.SURFACE);
        panel.setMaximumSize(new Dimension(500, 40));

        for (int i = 0; i < labels.length; i++) {
            final int val = values[i];
            JToggleButton btn = new JToggleButton(labels[i]);
            btn.setFont(new Font("Monospaced", Font.PLAIN, 13));
            btn.setForeground(AppFrame.TEXT_DIM);
            btn.setBackground(AppFrame.BG);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setPreferredSize(new Dimension(72, 34));

            btn.addActionListener(e -> {
                onSelect.accept(val);
                btn.setForeground(AppFrame.ACCENT);
                btn.setBackground(new Color(0x38, 0x38, 0x30));
            });

            btn.addChangeListener(e -> {
                if (!btn.isSelected()) {
                    btn.setForeground(AppFrame.TEXT_DIM);
                    btn.setBackground(AppFrame.BG);
                }
            });

            group.add(btn);
            panel.add(btn);

            if (val == defaultValue) {
                btn.setSelected(true);
                btn.setForeground(AppFrame.ACCENT);
                btn.setBackground(new Color(0x38, 0x38, 0x30));
            }
        }
        return panel;
    }
}
