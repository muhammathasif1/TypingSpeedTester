package typingspeedtester;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Arrays;
import java.util.Comparator;

public class CompetitionResults extends JFrame {

    public CompetitionResults(CompetitionRound.PlayerResult[] results, String sentence, int difficulty) {
        setTitle("TYPEX — Results");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(720, 620);
        setLocationRelativeTo(null);
        setResizable(false);
        setBackground(Theme.BG);

        CompetitionRound.PlayerResult[] sorted = results.clone();
        Arrays.sort(sorted, Comparator.comparingInt((CompetitionRound.PlayerResult r) -> r.wpm).reversed());
        CompetitionRound.PlayerResult winner = sorted[0];

        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(Theme.BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255,255,255,4));
                for (int x = 0; x < getWidth(); x += 32) g2.drawLine(x, 0, x, getHeight());
                for (int y = 0; y < getHeight(); y += 32) g2.drawLine(0, y, getWidth(), y);
            }
        };
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(24, 36, 22, 36));

        root.add(buildWinnerBanner(winner), BorderLayout.NORTH);
        root.add(buildTable(sorted), BorderLayout.CENTER);
        root.add(buildButtons(), BorderLayout.SOUTH);

        setContentPane(root);
        setVisible(true);
    }

    private JPanel buildWinnerBanner(CompetitionRound.PlayerResult winner) {
        JPanel banner = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.SURFACE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                GradientPaint gp = new GradientPaint(0, 0, Theme.alpha(winner.color, 50),
                    getWidth(), 0, Theme.alpha(winner.color, 10));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(Theme.alpha(winner.color, 60));
                g2.setStroke(new BasicStroke(3));
                g2.drawRoundRect(2, 2, getWidth()-5, getHeight()-5, 12, 12);
                g2.setColor(winner.color);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 12, 12);
            }
        };
        banner.setOpaque(false);
        banner.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JLabel crown = new JLabel("\uD83C\uDFC6  WINNER");
        crown.setFont(new Font("Courier New", Font.BOLD, 12));
        crown.setForeground(Theme.GOLD);

        JLabel nameLabel = new JLabel(winner.name);
        nameLabel.setFont(new Font("Courier New", Font.BOLD, 32));
        nameLabel.setForeground(winner.color);

        JLabel statsLabel = new JLabel(winner.wpm + " WPM  \u00b7  "
            + winner.accuracy + "% accuracy  \u00b7  "
            + winner.mistakes + " mistakes");
        statsLabel.setFont(Theme.MONO_SM);
        statsLabel.setForeground(Theme.TEXT_DIM);

        left.add(crown);
        left.add(Box.createVerticalStrut(4));
        left.add(nameLabel);
        left.add(Box.createVerticalStrut(4));
        left.add(statsLabel);

        // Big WPM on right
        JLabel bigWpm = new JLabel(String.valueOf(winner.wpm));
        bigWpm.setFont(new Font("Courier New", Font.BOLD, 52));
        bigWpm.setForeground(Theme.alpha(winner.color, 180));

        JLabel wpmLbl = new JLabel("WPM", SwingConstants.CENTER);
        wpmLbl.setFont(Theme.MONO_XS);
        wpmLbl.setForeground(Theme.TEXT_MUTED);

        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setOpaque(false);
        bigWpm.setAlignmentX(Component.RIGHT_ALIGNMENT);
        wpmLbl.setAlignmentX(Component.RIGHT_ALIGNMENT);
        right.add(bigWpm);
        right.add(wpmLbl);

        banner.add(left, BorderLayout.CENTER);
        banner.add(right, BorderLayout.EAST);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        wrapper.add(banner);
        return wrapper;
    }

    private JPanel buildTable(CompetitionRound.PlayerResult[] sorted) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        // Header
        JPanel header = makeRow("#", "PLAYER", "WPM", "ACCURACY", "MISTAKES", "TIME", true, Theme.TEXT_MUTED);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0, Theme.BORDER_CLR),
            BorderFactory.createEmptyBorder(7,8,7,8)
        ));
        panel.add(header);

        Color[] medals = {Theme.GOLD, Theme.SILVER, Theme.BRONZE};
        String[] ranks = {"1st","2nd","3rd","4th"};

        for (int i = 0; i < sorted.length; i++) {
            CompetitionRound.PlayerResult r = sorted[i];
            Color rankColor = i < 3 ? medals[i] : Theme.TEXT_MUTED;

            JPanel row = makeRow(ranks[i], r.name, String.valueOf(r.wpm),
                r.accuracy + "%", String.valueOf(r.mistakes), r.timeUsed + "s",
                false, r.color);

            ((JLabel)row.getComponent(0)).setForeground(rankColor);
            ((JLabel)row.getComponent(2)).setForeground(Theme.NEON_GREEN);
            ((JLabel)row.getComponent(3)).setForeground(
                r.accuracy >= 90 ? Theme.NEON_GREEN : r.accuracy >= 70 ? Theme.NEON_ORANGE : Theme.NEON_RED);
            ((JLabel)row.getComponent(4)).setForeground(
                r.mistakes == 0 ? Theme.NEON_GREEN : r.mistakes <= 3 ? Theme.NEON_ORANGE : Theme.NEON_RED);

            Color rowBg = i == 0 ? Theme.alpha(Theme.GOLD, 12) : i%2==0 ? Theme.SURFACE : Theme.BG;
            row.setBackground(rowBg);
            row.setOpaque(true);
            row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,1,0, Theme.BORDER_CLR),
                BorderFactory.createEmptyBorder(11,8,11,8)
            ));
            panel.add(row);
        }

        if (sorted.length >= 2) {
            int diff = sorted[0].wpm - sorted[1].wpm;
            JLabel note = new JLabel(sorted[0].name + " won by " + diff + " WPM over " + sorted[1].name + "!");
            note.setFont(new Font("Courier New", Font.ITALIC, 12));
            note.setForeground(Theme.TEXT_MUTED);
            note.setBorder(BorderFactory.createEmptyBorder(12, 4, 0, 0));
            note.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(note);
        }

        return panel;
    }

    private JPanel makeRow(String rank, String name, String wpm,
                            String acc, String mis, String time,
                            boolean header, Color nameColor) {
        JPanel row = new JPanel(new GridLayout(1, 6, 0, 0));
        row.setBackground(header ? Theme.SURFACE2 : Theme.BG);
        Font font = header ? new Font("Courier New", Font.BOLD, 10)
                           : new Font("Courier New", Font.PLAIN, 14);
        Color def = header ? Theme.TEXT_MUTED : Theme.TEXT_MAIN;

        for (int i = 0; i < 6; i++) {
            String[] vals = {rank, name, wpm, acc, mis, time};
            JLabel lbl = new JLabel(vals[i], SwingConstants.CENTER);
            lbl.setFont(font);
            lbl.setForeground(i == 1 ? nameColor : def);
            row.add(lbl);
        }
        return row;
    }

    private JPanel buildButtons() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        row.add(makeBtn("PLAY AGAIN", Theme.NEON_ORANGE, e -> { dispose(); new CompetitionSetup(); }));
        row.add(makeBtn("HOME", Theme.NEON_BLUE, e -> { dispose(); new HomeScreen(); }));
        row.add(makeBtn("SOLO MODE", Theme.NEON_GREEN, e -> { dispose(); new TypingSpeedTester(); }));
        return row;
    }

    private JButton makeBtn(String text, Color color, ActionListener al) {
        JButton btn = new JButton(text);
        btn.setFont(Theme.BTN);
        btn.setBackground(color);
        btn.setForeground(Theme.BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(148, 42));
        btn.addActionListener(al);
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(color.brighter()); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(color); }
        });
        return btn;
    }
}
