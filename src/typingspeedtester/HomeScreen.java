package typingspeedtester;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class HomeScreen extends JFrame {

    public HomeScreen() {
        setTitle("TYPEX");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        setBackground(Theme.BG);

        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(Theme.BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Subtle grid
                g2.setColor(new Color(255, 255, 255, 5));
                for (int x = 0; x < getWidth(); x += 32) g2.drawLine(x, 0, x, getHeight());
                for (int y = 0; y < getHeight(); y += 32) g2.drawLine(0, y, getWidth(), y);
            }
        };
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(32, 44, 28, 44));

        // ── Header ──
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 26, 0));

        JLabel title = new JLabel("TYPEX", SwingConstants.CENTER);
        title.setFont(new Font("Courier New", Font.BOLD, 54));
        title.setForeground(Theme.NEON_GREEN);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("choose your mode", SwingConstants.CENTER);
        sub.setFont(new Font("Courier New", Font.PLAIN, 13));
        sub.setForeground(Theme.TEXT_MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

        header.add(title);
        header.add(sub);

        // ── Cards ──
        JPanel cards = new JPanel(new GridLayout(1, 2, 22, 0));
        cards.setOpaque(false);

        cards.add(makeModeCard(
            "SOLO", "Practice Mode",
            new String[]{
                "3 difficulty levels",
                "60 sentences to type",
                "Live WPM tracking",
                "Accuracy percentage",
                "Mistakes counter",
                "Personal best WPM"
            },
            Theme.NEON_GREEN,
            e -> { dispose(); new TypingSpeedTester(); }
        ));

        cards.add(makeModeCard(
            "VS", "Competition Mode",
            new String[]{
                "2 to 4 players",
                "Same sentence - fair fight",
                "Turn-based typing",
                "Pass device between players",
                "Full podium rankings",
                "Gold / Silver / Bronze medals"
            },
            Theme.NEON_ORANGE,
            e -> { dispose(); new CompetitionSetup(); }
        ));

        // ── Footer ──
        JLabel footer = new JLabel("v4.0  \u00b7  Built with Java Swing", SwingConstants.CENTER);
        footer.setFont(Theme.MONO_XS);
        footer.setForeground(new Color(45, 45, 65));
        footer.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        root.add(header, BorderLayout.NORTH);
        root.add(cards, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        setVisible(true);
    }

    private JPanel makeModeCard(String badge, String subtitle, String[] features,
                                 Color color, ActionListener onPlay) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Card background
                g2.setColor(Theme.SURFACE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                // Top color band
                GradientPaint gp = new GradientPaint(0, 0, Theme.alpha(color, 40), 0, 60, Theme.alpha(color, 0));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), 60, 14, 14);
                g2.fillRect(0, 14, getWidth(), 46);
                // Border glow
                g2.setColor(Theme.alpha(color, 50));
                g2.setStroke(new BasicStroke(3));
                g2.drawRoundRect(2, 2, getWidth()-5, getHeight()-5, 14, 14);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 14, 14);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 18, 22));

        // Badge
        JLabel badgeLbl = new JLabel(badge, SwingConstants.CENTER);
        badgeLbl.setFont(new Font("Courier New", Font.BOLD, 38));
        badgeLbl.setForeground(color);
        badgeLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLbl = new JLabel(subtitle, SwingConstants.CENTER);
        subLbl.setFont(new Font("Courier New", Font.PLAIN, 12));
        subLbl.setForeground(Theme.TEXT_DIM);
        subLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        subLbl.setBorder(BorderFactory.createEmptyBorder(3, 0, 12, 0));

        // Divider
        JPanel divider = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, Theme.alpha(color, 0),
                    getWidth()/2, 0, color);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        divider.setOpaque(false);
        divider.setPreferredSize(new Dimension(100, 1));
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        badgeLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        subLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        divider.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(badgeLbl);
        top.add(subLbl);
        top.add(divider);
        top.add(Box.createVerticalStrut(10));

        // Feature list with scroll
        JPanel featurePanel = new JPanel();
        featurePanel.setLayout(new BoxLayout(featurePanel, BoxLayout.Y_AXIS));
        featurePanel.setBackground(Theme.SURFACE);
        featurePanel.setBorder(BorderFactory.createEmptyBorder(6, 2, 6, 2));

        for (String f : features) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
            row.setBackground(Theme.SURFACE);

            JLabel dot = new JLabel("\u25b8");
            dot.setFont(new Font("Courier New", Font.BOLD, 11));
            dot.setForeground(color);

            JLabel text = new JLabel(f);
            text.setFont(Theme.MONO_SM);
            text.setForeground(Theme.TEXT_MUTED);

            row.add(dot);
            row.add(text);
            featurePanel.add(row);
        }

        JScrollPane scroll = new JScrollPane(featurePanel);
        scroll.setOpaque(false);
        scroll.getViewport().setBackground(Theme.SURFACE);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(4, 0));
        scroll.getVerticalScrollBar().setBackground(Theme.SURFACE2);
        scroll.getVerticalScrollBar().setUnitIncrement(14);

        // Select button
        JButton btn = new JButton("SELECT  \u25ba");
        btn.setFont(new Font("Courier New", Font.BOLD, 13));
        btn.setBackground(color);
        btn.setForeground(Theme.BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, 44));
        btn.addActionListener(onPlay);
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(color.brighter()); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(color); }
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnRow.setOpaque(false);
        btnRow.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        btnRow.add(btn);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(top, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);

        card.add(center, BorderLayout.CENTER);
        card.add(btnRow, BorderLayout.SOUTH);

        return card;
    }
}
