package typingspeedtester;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class CompetitionRound extends JFrame {

    // Player result storage
    public static class PlayerResult {
        public String name;
        public int    wpm;
        public int    accuracy;
        public int    mistakes;
        public int    timeUsed;
        public Color  color;

        public PlayerResult(String name, Color color) {
            this.name  = name;
            this.color = color;
        }
    }

    private final List<String>         playerNames;
    private final String               sentence;
    private final int                  difficulty;
    private final PlayerResult[]       results;
    private       int                  currentPlayer = 0;

    // Per-round state
    private long    startTime;
    private boolean testStarted  = false;
    private boolean testFinished = false;
    private int     timeLeft;
    private int     mistakes     = 0;
    private Timer   countdownTimer;

    // UI
    private JLabel      headerLabel, playerNameLabel, turnLabel, timerLabel;
    private JLabel      wpmLive, accLive, mistakesLive;
    private JTextPane   sentencePane;
    private JTextArea   inputArea;
    private NeonProgressBar progressBar;
    private JPanel      playerDotsPanel;

    public CompetitionRound(List<String> names, String sentence, int difficulty) {
        this.playerNames = names;
        this.sentence    = sentence;
        this.difficulty  = difficulty;
        this.timeLeft    = Sentences.DIFF_TIMES[difficulty];
        this.results     = new PlayerResult[names.size()];

        for (int i = 0; i < names.size(); i++) {
            results[i] = new PlayerResult(names.get(i), Theme.PLAYER_COLORS[i]);
        }

        setTitle("TYPEX — Competition");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);
        setResizable(false);
        setBackground(Theme.BG);

        initUI();
        showHandoff(true);
        setVisible(true);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(Theme.BG);
        root.setBorder(BorderFactory.createEmptyBorder(20, 32, 20, 32));

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildCenter(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));

        // Left: title + turn info
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(Theme.BG);

        headerLabel = new JLabel("TYPEX  ·  COMPETITION");
        headerLabel.setFont(new Font("Courier New", Font.BOLD, 20));
        headerLabel.setForeground(Theme.NEON_ORANGE);

        turnLabel = new JLabel("");
        turnLabel.setFont(Theme.MONO_SM);
        turnLabel.setForeground(Theme.TEXT_MUTED);

        left.add(headerLabel);
        left.add(Box.createVerticalStrut(3));
        left.add(turnLabel);

        // Right: player dots
        playerDotsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        playerDotsPanel.setBackground(Theme.BG);
        rebuildPlayerDots();

        header.add(left, BorderLayout.WEST);
        header.add(playerDotsPanel, BorderLayout.EAST);
        return header;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(Theme.BG);

        // Current player banner
        playerNameLabel = new JLabel("", SwingConstants.CENTER);
        playerNameLabel.setFont(new Font("Courier New", Font.BOLD, 15));
        playerNameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        playerNameLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        center.add(playerNameLabel);

        // Sentence pane
        sentencePane = new JTextPane();
        sentencePane.setEditable(false);
        sentencePane.setBackground(Theme.SURFACE);
        sentencePane.setFont(Theme.MONO_LG);
        sentencePane.setBorder(BorderFactory.createCompoundBorder(
            new NeonBorder(Theme.NEON_ORANGE, 1),
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));
        sentencePane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        center.add(sentencePane);
        center.add(Box.createVerticalStrut(4));

        // Progress bar
        progressBar = new NeonProgressBar(Theme.NEON_ORANGE);
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 5));
        progressBar.setMinimumSize(new Dimension(100, 5));
        progressBar.setPreferredSize(new Dimension(100, 5));
        center.add(progressBar);
        center.add(Box.createVerticalStrut(12));

        // Input area
        inputArea = new JTextArea(4, 40);
        inputArea.setFont(Theme.MONO_LG);
        inputArea.setBackground(Theme.SURFACE2);
        inputArea.setForeground(Theme.TEXT_MAIN);
        inputArea.setCaretColor(Theme.NEON_ORANGE);
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        inputArea.setEnabled(false);
        inputArea.setBorder(BorderFactory.createCompoundBorder(
            new NeonBorder(Theme.BORDER_CLR, 1),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        inputArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        inputArea.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                int code = e.getKeyCode();
                // Enter key = submit / finish
                if (code == KeyEvent.VK_ENTER) {
                    e.consume();
                    if (testStarted && !testFinished) {
                        finishRound(inputArea.getText().trim());
                    }
                    return;
                }
                // Block backspace, delete, and erasing shortcuts
                if (code == KeyEvent.VK_BACK_SPACE ||
                    code == KeyEvent.VK_DELETE ||
                    (e.isControlDown() && (code == KeyEvent.VK_A ||
                                          code == KeyEvent.VK_X ||
                                          code == KeyEvent.VK_Z ||
                                          code == KeyEvent.VK_BACK_SPACE))) {
                    e.consume();
                }
            }
            @Override public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() != KeyEvent.VK_ENTER) onInput();
            }
        });
        center.add(inputArea);
        center.add(Box.createVerticalStrut(18));

        // Stats row
        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setBackground(Theme.BG);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));

        wpmLive      = addStat(stats, "0",    "LIVE WPM",   Theme.NEON_GREEN);
        accLive      = addStat(stats, "—",    "ACCURACY",   Theme.NEON_BLUE);
        timerLabel   = addStat(stats, timeLeft + "s", "TIME LEFT", Theme.NEON_ORANGE);
        mistakesLive = addStat(stats, "0",    "MISTAKES",   Theme.NEON_RED);

        // Replace last stat with mistakes (we have 4 but used mistakesLive in 4th slot)
        // Actually rebuild as 4 columns
        stats.setLayout(new GridLayout(1, 4, 12, 0));
        center.add(stats);

        return center;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(Theme.BG);
        footer.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        // This button changes role based on state
        JButton actionBtn = new JButton("WAITING...");
        actionBtn.setFont(Theme.BTN);
        actionBtn.setBackground(Theme.SURFACE2);
        actionBtn.setForeground(Theme.TEXT_MUTED);
        actionBtn.setFocusPainted(false);
        actionBtn.setBorderPainted(false);
        actionBtn.setPreferredSize(new Dimension(200, 42));
        actionBtn.setEnabled(false);
        footer.add(actionBtn);

        return footer;
    }

    // ── Called to show the "Player X — get ready" handoff screen ──
    private void showHandoff(boolean isFirst) {
        // Reset round state
        if (countdownTimer != null) countdownTimer.cancel();
        testStarted  = false;
        testFinished = false;
        mistakes     = 0;
        timeLeft     = Sentences.DIFF_TIMES[difficulty];

        inputArea.setText("");
        inputArea.setEnabled(false);
        progressBar.setProgress(0);
        renderSentence("");
        updateStats("", false);
        timerLabel.setText(timeLeft + "s");
        timerLabel.setForeground(Theme.NEON_ORANGE);
        mistakesLive.setText("0");

        Color pColor = Theme.PLAYER_COLORS[currentPlayer];
        String pName = playerNames.get(currentPlayer);

        playerNameLabel.setText("Now typing:  " + pName);
        playerNameLabel.setForeground(pColor);
        turnLabel.setText("Round " + (currentPlayer+1) + " of " + playerNames.size()
                + "  ·  " + Sentences.DIFF_NAMES[difficulty]);

        // Update sentence border color to player color
        sentencePane.setBorder(BorderFactory.createCompoundBorder(
            new NeonBorder(pColor, 1),
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));
        progressBar.setColor(pColor);
        inputArea.setCaretColor(pColor);

        rebuildPlayerDots();

        // Show handoff dialog
        showHandoffDialog(pName, pColor, isFirst);
    }

    private void showHandoffDialog(String name, Color color, boolean isFirst) {
        JDialog dlg = new JDialog(this, "", true);
        dlg.setUndecorated(true);
        dlg.setSize(420, 240);
        dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 14, 14);
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel playerNum = new JLabel("PLAYER " + (currentPlayer+1) + " OF " + playerNames.size(), SwingConstants.CENTER);
        playerNum.setFont(Theme.MONO_SM);
        playerNum.setForeground(Theme.TEXT_MUTED);
        playerNum.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nameLabel = new JLabel(name, SwingConstants.CENTER);
        nameLabel.setFont(new Font("Courier New", Font.BOLD, 30));
        nameLabel.setForeground(color);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel instr = new JLabel("It's your turn! Press START when ready.", SwingConstants.CENTER);
        instr.setFont(Theme.MONO_SM);
        instr.setForeground(Theme.TEXT_DIM);
        instr.setAlignmentX(Component.CENTER_ALIGNMENT);
        instr.setBorder(BorderFactory.createEmptyBorder(8, 0, 20, 0));

        JButton startBtn = new JButton("START MY TURN  ▶");
        startBtn.setFont(Theme.BTN);
        startBtn.setBackground(color);
        startBtn.setForeground(Theme.BG);
        startBtn.setFocusPainted(false);
        startBtn.setBorderPainted(false);
        startBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        startBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        startBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        startBtn.addActionListener(e -> {
            dlg.dispose();
            beginTyping();
        });

        p.add(playerNum);
        p.add(Box.createVerticalStrut(6));
        p.add(nameLabel);
        p.add(instr);
        p.add(startBtn);

        dlg.setContentPane(p);
        dlg.setVisible(true);
    }

    private void beginTyping() {
        inputArea.setEnabled(true);
        inputArea.requestFocus();
        renderSentence("");
    }

    private void onInput() {
        if (testFinished) return;
        String typed = inputArea.getText();

        if (!testStarted && !typed.isEmpty()) {
            testStarted = true;
            startTime   = System.currentTimeMillis();
            startCountdown();
        }

        // Count mistakes
        mistakes = 0;
        for (int i = 0; i < Math.min(typed.length(), sentence.length()); i++) {
            if (typed.charAt(i) != sentence.charAt(i)) mistakes++;
        }
        mistakesLive.setText(String.valueOf(mistakes));
        mistakesLive.setForeground(mistakes == 0 ? Theme.NEON_GREEN
                : mistakes <= 3 ? Theme.NEON_ORANGE : Theme.NEON_RED);

        renderSentence(typed);
        updateStats(typed, true);

        double pct = Math.min(1.0, (double) typed.length() / sentence.length());
        progressBar.setProgress((int)(pct * 100));

        if (typed.equals(sentence)) finishRound(typed);
    }

    private void startCountdown() {
        countdownTimer = new Timer();
        countdownTimer.scheduleAtFixedRate(new TimerTask() {
            @Override public void run() {
                timeLeft--;
                SwingUtilities.invokeLater(() -> {
                    timerLabel.setText(timeLeft + "s");
                    if (timeLeft <= 10) timerLabel.setForeground(Theme.NEON_RED);
                    if (timeLeft <= 0) {
                        countdownTimer.cancel();
                        finishRound(inputArea.getText());
                    }
                });
            }
        }, 1000, 1000);
    }

    private void updateStats(String typed, boolean live) {
        if (!live || !testStarted || typed.isEmpty()) return;
        double elapsed = (System.currentTimeMillis() - startTime) / 60000.0;
        if (elapsed == 0) return;

        int words = typed.trim().split("\\s+").length;
        wpmLive.setText(String.valueOf((int)(words / elapsed)));

        int correct = 0;
        for (int i = 0; i < Math.min(typed.length(), sentence.length()); i++)
            if (typed.charAt(i) == sentence.charAt(i)) correct++;
        int acc = typed.isEmpty() ? 100 : (int)(correct * 100.0 / typed.length());
        accLive.setText(acc + "%");
        accLive.setForeground(acc >= 90 ? Theme.NEON_GREEN : acc >= 70 ? Theme.NEON_ORANGE : Theme.NEON_RED);
    }

    private void finishRound(String typed) {
        if (testFinished) return;
        testFinished = true;
        if (countdownTimer != null) countdownTimer.cancel();
        inputArea.setEnabled(false);

        double elapsed = (System.currentTimeMillis() - startTime) / 60000.0;
        int words    = typed.trim().isEmpty() ? 0 : typed.trim().split("\\s+").length;
        int finalWpm = elapsed > 0 ? (int)(words / elapsed) : 0;

        int correct = 0;
        for (int i = 0; i < Math.min(typed.length(), sentence.length()); i++)
            if (typed.charAt(i) == sentence.charAt(i)) correct++;
        int finalAcc  = typed.isEmpty() ? 0 : (int)(correct * 100.0 / typed.length());
        int timeUsed  = Sentences.DIFF_TIMES[difficulty] - timeLeft;

        results[currentPlayer].wpm       = finalWpm;
        results[currentPlayer].accuracy  = finalAcc;
        results[currentPlayer].mistakes  = mistakes;
        results[currentPlayer].timeUsed  = timeUsed;

        // Show between-player dialog
        showRoundDoneDialog(finalWpm, finalAcc, mistakes);
    }

    private void showRoundDoneDialog(int wpm, int acc, int mistakes) {
        Color pColor = Theme.PLAYER_COLORS[currentPlayer];
        String pName = playerNames.get(currentPlayer);
        boolean isLast = (currentPlayer == playerNames.size() - 1);

        JDialog dlg = new JDialog(this, "", true);
        dlg.setUndecorated(true);
        dlg.setSize(420, 300);
        dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(pColor);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 14, 14);
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(22, 30, 22, 30));

        JLabel doneTitle = new JLabel(pName + " — Done!", SwingConstants.CENTER);
        doneTitle.setFont(new Font("Courier New", Font.BOLD, 20));
        doneTitle.setForeground(pColor);
        doneTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Mini stats
        JPanel miniStats = new JPanel(new GridLayout(1, 3, 10, 0));
        miniStats.setBackground(Theme.BG);
        miniStats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        miniStats.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));
        addMiniStat(miniStats, String.valueOf(wpm), "WPM", Theme.NEON_GREEN);
        addMiniStat(miniStats, acc + "%", "ACC",
                acc >= 90 ? Theme.NEON_GREEN : acc >= 70 ? Theme.NEON_ORANGE : Theme.NEON_RED);
        addMiniStat(miniStats, String.valueOf(mistakes), "MISTAKES",
                mistakes == 0 ? Theme.NEON_GREEN : mistakes <= 3 ? Theme.NEON_ORANGE : Theme.NEON_RED);

        JLabel nextInstr = new JLabel(isLast
                ? "All players done! See final results."
                : "Pass the device to " + playerNames.get(currentPlayer+1) + "!",
                SwingConstants.CENTER);
        nextInstr.setFont(Theme.MONO_SM);
        nextInstr.setForeground(Theme.TEXT_DIM);
        nextInstr.setAlignmentX(Component.CENTER_ALIGNMENT);
        nextInstr.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JButton nextBtn = new JButton(isLast ? "SEE RESULTS  🏆" : "NEXT PLAYER  ▶");
        nextBtn.setFont(Theme.BTN);
        nextBtn.setBackground(isLast ? Theme.NEON_GREEN : Theme.NEON_ORANGE);
        nextBtn.setForeground(Theme.BG);
        nextBtn.setFocusPainted(false);
        nextBtn.setBorderPainted(false);
        nextBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nextBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        nextBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        nextBtn.addActionListener(e -> {
            dlg.dispose();
            if (isLast) {
                dispose();
                new CompetitionResults(results, sentence, difficulty);
            } else {
                currentPlayer++;
                showHandoff(false);
            }
        });

        p.add(doneTitle);
        p.add(miniStats);
        p.add(nextInstr);
        p.add(nextBtn);

        dlg.setContentPane(p);
        dlg.setVisible(true);
    }

    private void addMiniStat(JPanel parent, String val, String lbl, Color color) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 2));
        card.setBackground(Theme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER_CLR, 1),
            BorderFactory.createEmptyBorder(8, 6, 8, 6)
        ));
        JLabel v = new JLabel(val, SwingConstants.CENTER);
        v.setFont(Theme.STAT_MD);
        v.setForeground(color);
        JLabel l = new JLabel(lbl, SwingConstants.CENTER);
        l.setFont(Theme.MONO_XS);
        l.setForeground(Theme.TEXT_MUTED);
        card.add(v); card.add(l);
        parent.add(card);
    }

    private JLabel addStat(JPanel parent, String val, String lbl, Color color) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 2));
        card.setBackground(Theme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER_CLR, 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        JLabel v = new JLabel(val, SwingConstants.CENTER);
        v.setFont(Theme.STAT_LG);
        v.setForeground(color);
        JLabel l = new JLabel(lbl, SwingConstants.CENTER);
        l.setFont(Theme.MONO_XS);
        l.setForeground(Theme.TEXT_MUTED);
        card.add(v); card.add(l);
        parent.add(card);
        return v;
    }

    private void rebuildPlayerDots() {
        playerDotsPanel.removeAll();
        for (int i = 0; i < playerNames.size(); i++) {
            JLabel dot = new JLabel("● " + playerNames.get(i));
            dot.setFont(Theme.MONO_SM);
            boolean done    = (i < currentPlayer);
            boolean current = (i == currentPlayer);
            dot.setForeground(done ? new Color(60, 80, 60)
                    : current ? Theme.PLAYER_COLORS[i]
                    : Theme.TEXT_MUTED);
            if (done) {
                dot.setText("✓ " + playerNames.get(i));
            }
            playerDotsPanel.add(dot);
            if (i < playerNames.size()-1) {
                JLabel sep = new JLabel("·");
                sep.setForeground(Theme.BORDER_CLR);
                playerDotsPanel.add(sep);
            }
        }
        playerDotsPanel.revalidate();
        playerDotsPanel.repaint();
    }

    private void renderSentence(String typed) {
        StyledDocument doc = sentencePane.getStyledDocument();
        try { doc.remove(0, doc.getLength()); } catch (BadLocationException ignored) {}

        Color pColor = Theme.PLAYER_COLORS[currentPlayer];

        for (int i = 0; i < sentence.length(); i++) {
            SimpleAttributeSet attr = new SimpleAttributeSet();
            StyleConstants.setFontFamily(attr, "Courier New");
            StyleConstants.setFontSize(attr, 17);

            if (i < typed.length()) {
                if (typed.charAt(i) == sentence.charAt(i)) {
                    StyleConstants.setForeground(attr, Theme.NEON_GREEN);
                } else {
                    StyleConstants.setForeground(attr, Theme.NEON_RED);
                    StyleConstants.setBackground(attr, new Color(255, 70, 90, 30));
                }
            } else if (i == typed.length()) {
                StyleConstants.setForeground(attr, Theme.TEXT_MAIN);
                StyleConstants.setBackground(attr, new Color(
                    pColor.getRed(), pColor.getGreen(), pColor.getBlue(), 40));
            } else {
                StyleConstants.setForeground(attr, Theme.TEXT_DIM);
            }

            try { doc.insertString(doc.getLength(), String.valueOf(sentence.charAt(i)), attr); }
            catch (BadLocationException ignored) {}
        }
    }
}
