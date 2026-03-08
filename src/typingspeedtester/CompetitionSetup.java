package typingspeedtester;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class CompetitionSetup extends JFrame {

    private int playerCount = 2;
    private JPanel nameFieldsPanel;
    private List<JTextField> nameFields = new ArrayList<>();
    private JButton[] countButtons = new JButton[3];
    private int difficulty = 1;
    private JButton[] diffButtons = new JButton[3];

    public CompetitionSetup() {
        setTitle("TYPEX — Competition Setup");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        setBackground(Theme.BG);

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
        root.setBorder(BorderFactory.createEmptyBorder(28, 44, 24, 44));

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildForm(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        setContentPane(root);
        setVisible(true);
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 22, 0));

        JLabel title = new JLabel("COMPETITION SETUP", SwingConstants.CENTER);
        title.setFont(new Font("Courier New", Font.BOLD, 24));
        title.setForeground(Theme.NEON_ORANGE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Configure your challenge", SwingConstants.CENTER);
        sub.setFont(Theme.MONO_SM);
        sub.setForeground(Theme.TEXT_MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

        p.add(title);
        p.add(sub);
        return p;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        // Number of players
        form.add(sectionLabel("NUMBER OF PLAYERS"));
        form.add(Box.createVerticalStrut(10));

        JPanel countRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        countRow.setOpaque(false);
        for (int i = 0; i < 3; i++) {
            final int n = i + 2;
            JButton btn = makeToggleBtn(n + " Players", n == playerCount, Theme.NEON_ORANGE);
            btn.addActionListener(e -> { playerCount = n; refreshCountButtons(n); rebuildNameFields(); });
            countButtons[i] = btn;
            countRow.add(btn);
        }
        form.add(countRow);
        form.add(Box.createVerticalStrut(22));

        // Difficulty
        form.add(sectionLabel("DIFFICULTY"));
        form.add(Box.createVerticalStrut(10));

        JPanel diffRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        diffRow.setOpaque(false);
        Color[] dc = {Theme.NEON_GREEN, Theme.NEON_BLUE, Theme.NEON_ORANGE};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            JButton btn = makeToggleBtn(Sentences.DIFF_NAMES[i], i == difficulty, dc[i]);
            btn.addActionListener(e -> { difficulty = idx; refreshDiffButtons(); });
            diffButtons[i] = btn;
            diffRow.add(btn);
        }
        form.add(diffRow);
        form.add(Box.createVerticalStrut(22));

        // Player names
        form.add(sectionLabel("PLAYER NAMES"));
        form.add(Box.createVerticalStrut(10));

        nameFieldsPanel = new JPanel();
        nameFieldsPanel.setLayout(new BoxLayout(nameFieldsPanel, BoxLayout.Y_AXIS));
        nameFieldsPanel.setOpaque(false);
        form.add(nameFieldsPanel);

        rebuildNameFields();
        return form;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        // Divider line
        JPanel line = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, Theme.alpha(Theme.NEON_ORANGE, 0),
                    getWidth()/2, 0, Theme.NEON_ORANGE);
                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),1);
            }
        };
        line.setPreferredSize(new Dimension(100, 1));
        line.setOpaque(false);

        JPanel btnRow = new JPanel(new BorderLayout());
        btnRow.setOpaque(false);
        btnRow.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        JButton backBtn = new JButton("\u2190  BACK");
        backBtn.setFont(Theme.BTN);
        backBtn.setBackground(Theme.SURFACE2);
        backBtn.setForeground(Theme.TEXT_MUTED);
        backBtn.setFocusPainted(false);
        backBtn.setBorder(BorderFactory.createLineBorder(Theme.BORDER_CLR, 1));
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backBtn.setPreferredSize(new Dimension(110, 44));
        backBtn.addActionListener(e -> { dispose(); new HomeScreen(); });

        JButton startBtn = new JButton("START COMPETITION  \u25ba");
        startBtn.setFont(Theme.BTN);
        startBtn.setBackground(Theme.NEON_ORANGE);
        startBtn.setForeground(Theme.BG);
        startBtn.setFocusPainted(false);
        startBtn.setBorderPainted(false);
        startBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        startBtn.setPreferredSize(new Dimension(230, 44));
        startBtn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { startBtn.setBackground(Theme.NEON_ORANGE.brighter()); }
            @Override public void mouseExited(MouseEvent e)  { startBtn.setBackground(Theme.NEON_ORANGE); }
        });
        startBtn.addActionListener(e -> {
            List<String> names = new ArrayList<>();
            for (JTextField tf : nameFields) {
                String name = tf.getText().trim();
                if (name.isEmpty()) name = "Player " + (names.size() + 1);
                names.add(name);
            }
            String sentence = Sentences.getRandom(difficulty);
            dispose();
            new CompetitionRound(names, sentence, difficulty);
        });

        btnRow.add(backBtn, BorderLayout.WEST);
        btnRow.add(startBtn, BorderLayout.EAST);

        JPanel fp = new JPanel(new BorderLayout());
        fp.setOpaque(false);
        fp.add(line, BorderLayout.NORTH);
        fp.add(btnRow, BorderLayout.CENTER);
        return fp;
    }

    private void rebuildNameFields() {
        nameFieldsPanel.removeAll();
        nameFields.clear();

        for (int i = 0; i < playerCount; i++) {
            Color pColor = Theme.PLAYER_COLORS[i];

            JPanel row = new JPanel(new BorderLayout(12, 0));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

            // Color indicator
            JPanel indicator = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(pColor);
                    g2.fillOval(0, (getHeight()-10)/2, 10, 10);
                }
            };
            indicator.setOpaque(false);
            indicator.setPreferredSize(new Dimension(20, 40));

            JLabel lbl = new JLabel("P" + (i+1));
            lbl.setFont(new Font("Courier New", Font.BOLD, 12));
            lbl.setForeground(pColor);
            lbl.setPreferredSize(new Dimension(28, 40));

            JTextField tf = new JTextField("Player " + (i+1));
            tf.setFont(Theme.MONO_MD);
            tf.setBackground(Theme.SURFACE2);
            tf.setForeground(Theme.TEXT_MAIN);
            tf.setCaretColor(pColor);
            tf.setBorder(BorderFactory.createCompoundBorder(
                new NeonBorder(Theme.alpha(pColor, 120), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
            tf.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { tf.selectAll(); }
            });

            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            left.setOpaque(false);
            left.setPreferredSize(new Dimension(52, 40));
            left.add(indicator);
            left.add(lbl);

            nameFields.add(tf);
            row.add(left, BorderLayout.WEST);
            row.add(tf, BorderLayout.CENTER);
            nameFieldsPanel.add(row);
        }

        nameFieldsPanel.revalidate();
        nameFieldsPanel.repaint();
    }

    private void refreshCountButtons(int selected) {
        for (int i = 0; i < 3; i++)
            styleToggleBtn(countButtons[i], i+2 == selected, Theme.NEON_ORANGE);
    }

    private void refreshDiffButtons() {
        Color[] dc = {Theme.NEON_GREEN, Theme.NEON_BLUE, Theme.NEON_ORANGE};
        for (int i = 0; i < 3; i++)
            styleToggleBtn(diffButtons[i], i == difficulty, dc[i]);
    }

    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Courier New", Font.BOLD, 10));
        lbl.setForeground(Theme.TEXT_MUTED);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 0));
        return lbl;
    }

    private JButton makeToggleBtn(String text, boolean selected, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(Theme.BTN_SM);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 34));
        styleToggleBtn(btn, selected, color);
        return btn;
    }

    private void styleToggleBtn(JButton btn, boolean selected, Color color) {
        if (selected) {
            btn.setBackground(color);
            btn.setForeground(Theme.BG);
            btn.setBorderPainted(false);
        } else {
            btn.setBackground(Theme.SURFACE2);
            btn.setForeground(Theme.TEXT_DIM);
            btn.setBorder(BorderFactory.createLineBorder(Theme.BORDER_CLR, 1));
        }
    }
}
