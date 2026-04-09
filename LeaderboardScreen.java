package typingtest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class LeaderboardScreen extends JPanel {

    private static final Color GOLD   = new Color(0xE2, 0xB7, 0x14);
    private static final Color SILVER = new Color(0xAA, 0xAA, 0xAA);
    private static final Color BRONZE = new Color(0xCD, 0x7F, 0x32);

    public LeaderboardScreen(AppFrame frame) {
        setBackground(AppFrame.BG);
        setLayout(new BorderLayout());

        // ── Header ────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppFrame.BG);
        header.setBorder(new EmptyBorder(24, 44, 12, 44));

        JLabel title = new JLabel("leaderboard");
        title.setFont(new Font("Monospaced", Font.BOLD, 28));
        title.setForeground(AppFrame.ACCENT);

        JButton backBtn = new JButton("← back");
        backBtn.setFont(new Font("Monospaced", Font.PLAIN, 13));
        backBtn.setForeground(AppFrame.TEXT_DIM);
        backBtn.setBackground(AppFrame.BG);
        backBtn.setBorderPainted(false);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { backBtn.setForeground(AppFrame.ACCENT); }
            public void mouseExited(MouseEvent e)  { backBtn.setForeground(AppFrame.TEXT_DIM); }
        });
        backBtn.addActionListener(e -> frame.showScreen(AppFrame.SCREEN_HOME));

        header.add(title,   BorderLayout.WEST);
        header.add(backBtn, BorderLayout.EAST);

        // ── Table ─────────────────────────────────────────────────────────
        JPanel tableWrapper = new JPanel();
        tableWrapper.setBackground(AppFrame.BG);
        tableWrapper.setBorder(new EmptyBorder(0, 44, 24, 44));
        tableWrapper.setLayout(new BoxLayout(tableWrapper, BoxLayout.Y_AXIS));

        // Column header row
        tableWrapper.add(tableHeaderRow());
        tableWrapper.add(Box.createVerticalStrut(4));
        tableWrapper.add(divider());

        List<LeaderboardManager.LeaderboardEntry> entries = frame.getLeaderboard().getEntries();

        if (entries.isEmpty()) {
            JLabel empty = new JLabel("no scores yet — be the first!");
            empty.setFont(new Font("Monospaced", Font.PLAIN, 14));
            empty.setForeground(AppFrame.TEXT_DIM);
            empty.setAlignmentX(CENTER_ALIGNMENT);
            tableWrapper.add(Box.createVerticalStrut(40));
            tableWrapper.add(empty);
        } else {
            for (int i = 0; i < entries.size(); i++) {
                tableWrapper.add(Box.createVerticalStrut(2));
                tableWrapper.add(tableRow(i + 1, entries.get(i)));
            }
        }

        JScrollPane scroll = new JScrollPane(tableWrapper);
        scroll.setBorder(null);
        scroll.setBackground(AppFrame.BG);
        scroll.getViewport().setBackground(AppFrame.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(header, BorderLayout.NORTH);
        add(scroll,  BorderLayout.CENTER);
    }

    // ── Row builders ─────────────────────────────────────────────────────

    private JPanel tableHeaderRow() {
        JPanel row = new JPanel(new GridLayout(1, 6));
        row.setBackground(AppFrame.BG);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        String[] cols = {"#", "name", "wpm", "accuracy", "time", "date"};
        for (String col : cols) {
            JLabel l = new JLabel(col.toUpperCase());
            l.setFont(new Font("Monospaced", Font.BOLD, 11));
            l.setForeground(AppFrame.TEXT_DIM);
            row.add(l);
        }
        return row;
    }

    private JPanel tableRow(int rank, LeaderboardManager.LeaderboardEntry e) {
        JPanel row = new JPanel(new GridLayout(1, 6));
        Color bg = (rank % 2 == 0) ? AppFrame.SURFACE : AppFrame.BG;
        row.setBackground(bg);
        row.setBorder(new EmptyBorder(8, 0, 8, 0));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        Color rankColor = switch (rank) {
            case 1 -> GOLD;
            case 2 -> SILVER;
            case 3 -> BRONZE;
            default -> AppFrame.TEXT_DIM;
        };

        row.add(cell(rank == 1 ? "🥇" : rank == 2 ? "🥈" : rank == 3 ? "🥉" : String.valueOf(rank),
                rankColor, Font.BOLD));
        row.add(cell(e.getName(),                              AppFrame.TEXT_NORMAL, Font.PLAIN));
        row.add(cell(e.getWpm() + " wpm",                     AppFrame.ACCENT,      Font.BOLD));
        row.add(cell(String.format("%.1f%%", e.getAccuracy()), AppFrame.TEXT_NORMAL, Font.PLAIN));
        row.add(cell(e.getDuration() + "s · " + e.getDifficulty().toLowerCase(),
                AppFrame.TEXT_DIM, Font.PLAIN));
        row.add(cell(e.getDateTime(),                          AppFrame.TEXT_DIM,    Font.PLAIN));

        return row;
    }

    private JLabel cell(String text, Color color, int style) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Monospaced", style, 14));
        l.setForeground(color);
        return l;
    }

    private JSeparator divider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0x3A, 0x3A, 0x3A));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }
}
