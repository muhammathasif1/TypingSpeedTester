package typingspeedtester;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Timer;
import java.util.TimerTask;

public class TypingSpeedTester extends JFrame {

    private int     difficulty   = 1;
    private String  sentence     = "";
    private long    startTime    = 0;
    private boolean testStarted  = false;
    private boolean testFinished = false;
    private Timer   countdownTimer;
    private int     timeLeft     = 60;
    private int     mistakes     = 0;
    private int     bestWpm      = 0;

    private JTextPane        sentencePane;
    private JTextArea        inputArea;
    private JLabel           wpmVal, accVal, timerVal, mistakesVal, bestVal;
    private JLabel           statusLabel;
    private JButton          startBtn;
    private JButton[]        diffBtns = new JButton[3];
    private NeonProgressBar  progressBar;

    public TypingSpeedTester() {
        setTitle("TYPEX \u2014 Solo");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 660);
        setLocationRelativeTo(null);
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
        root.setBorder(BorderFactory.createEmptyBorder(18, 30, 18, 30));
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildCenter(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);
        setContentPane(root);
        loadSentence();
        setVisible(true);
    }

    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setOpaque(false);
        h.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));

        JLabel title = new JLabel("TYPEX");
        title.setFont(new Font("Courier New", Font.BOLD, 24));
        title.setForeground(Theme.NEON_GREEN);

        JLabel mode = new JLabel("  \u00b7  SOLO MODE");
        mode.setFont(Theme.MONO_SM);
        mode.setForeground(Theme.TEXT_MUTED);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(title); left.add(mode);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JLabel diffLbl = new JLabel("LEVEL:");
        diffLbl.setFont(Theme.BTN_SM);
        diffLbl.setForeground(Theme.TEXT_MUTED);
        right.add(diffLbl);

        Color[] dc = {Theme.NEON_GREEN, Theme.NEON_BLUE, Theme.NEON_ORANGE};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            JButton btn = makeToggle(Sentences.DIFF_NAMES[i], dc[i], i == difficulty);
            btn.addActionListener(e -> setDiff(idx));
            diffBtns[i] = btn;
            right.add(btn);
        }

        JButton homeBtn = new JButton("\u2302  HOME");
        homeBtn.setFont(Theme.BTN_SM);
        homeBtn.setBackground(Theme.SURFACE2);
        homeBtn.setForeground(Theme.TEXT_MUTED);
        homeBtn.setFocusPainted(false);
        homeBtn.setBorder(BorderFactory.createLineBorder(Theme.BORDER_CLR, 1));
        homeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        homeBtn.setPreferredSize(new Dimension(88, 30));
        homeBtn.addActionListener(e -> { dispose(); new HomeScreen(); });
        right.add(homeBtn);

        h.add(left, BorderLayout.WEST);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    private JPanel buildCenter() {
        JPanel c = new JPanel();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setOpaque(false);

        // Sentence display
        sentencePane = new JTextPane();
        sentencePane.setEditable(false);
        sentencePane.setBackground(Theme.SURFACE);
        sentencePane.setFont(Theme.MONO_LG);
        sentencePane.setBorder(BorderFactory.createCompoundBorder(
            new NeonBorder(Theme.NEON_GREEN, 1),
            BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));
        sentencePane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));
        sentencePane.setMinimumSize(new Dimension(100, 80));
        c.add(sentencePane);
        c.add(Box.createVerticalStrut(5));

        // Progress bar
        progressBar = new NeonProgressBar(Theme.NEON_GREEN);
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
        progressBar.setMinimumSize(new Dimension(100, 6));
        progressBar.setPreferredSize(new Dimension(100, 6));
        c.add(progressBar);
        c.add(Box.createVerticalStrut(14));

        // Input area
        inputArea = new JTextArea(4, 40);
        inputArea.setFont(Theme.MONO_LG);
        inputArea.setBackground(Theme.SURFACE2);
        inputArea.setForeground(Theme.TEXT_MAIN);
        inputArea.setCaretColor(Theme.NEON_GREEN);
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        inputArea.setEnabled(false);
        inputArea.setBorder(BorderFactory.createCompoundBorder(
            new NeonBorder(Theme.BORDER_CLR, 1),
            BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));
        inputArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));
        inputArea.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_ENTER) {
                    e.consume();
                    if (testStarted && !testFinished)
                        finishTest(inputArea.getText().trim());
                    return;
                }
                if (code == KeyEvent.VK_BACK_SPACE || code == KeyEvent.VK_DELETE ||
                    (e.isControlDown() && (code == KeyEvent.VK_A || code == KeyEvent.VK_X ||
                     code == KeyEvent.VK_Z || code == KeyEvent.VK_BACK_SPACE)))
                    e.consume();
            }
            @Override public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() != KeyEvent.VK_ENTER) onInput();
            }
        });
        c.add(inputArea);
        c.add(Box.createVerticalStrut(18));

        // Stats row — 5 cards
        JPanel stats = new JPanel(new GridLayout(1, 5, 10, 0));
        stats.setOpaque(false);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        wpmVal      = addStatCard(stats, "0",   "WPM",        Theme.NEON_GREEN);
        accVal      = addStatCard(stats, "\u2014", "ACCURACY", Theme.NEON_BLUE);
        timerVal    = addStatCard(stats, "\u2014", "TIME LEFT", Theme.NEON_ORANGE);
        mistakesVal = addStatCard(stats, "0",   "MISTAKES",   Theme.NEON_RED);
        bestVal     = addStatCard(stats, "0",   "BEST WPM",   Theme.TEXT_DIM);

        c.add(stats);
        c.add(Box.createVerticalStrut(14));

        // Status bar
        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        statusRow.setOpaque(false);

        statusLabel = new JLabel("SELECT LEVEL  \u00b7  PRESS START");
        statusLabel.setFont(Theme.MONO_SM);
        statusLabel.setForeground(Theme.TEXT_MUTED);
        statusRow.add(statusLabel);
        c.add(statusRow);

        return c;
    }

    private JPanel buildFooter() {
        JPanel f = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        f.setOpaque(false);
        f.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        startBtn = new JButton("\u25ba  START");
        startBtn.setFont(Theme.BTN);
        startBtn.setBackground(Theme.NEON_GREEN);
        startBtn.setForeground(Theme.BG);
        startBtn.setFocusPainted(false);
        startBtn.setBorderPainted(false);
        startBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        startBtn.setPreferredSize(new Dimension(160, 44));
        startBtn.addActionListener(e -> startTest());
        startBtn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { startBtn.setBackground(Theme.NEON_GREEN.brighter()); }
            @Override public void mouseExited(MouseEvent e)  { startBtn.setBackground(Theme.NEON_GREEN); }
        });
        f.add(startBtn);

        JLabel hint = new JLabel("Press ENTER to submit when done");
        hint.setFont(Theme.MONO_XS);
        hint.setForeground(Theme.TEXT_MUTED);
        hint.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));
        f.add(hint);

        return f;
    }

    // ── Logic ────────────────────────────────────────────────────────────
    private void setDiff(int d) {
        difficulty = d;
        Color[] dc = {Theme.NEON_GREEN, Theme.NEON_BLUE, Theme.NEON_ORANGE};
        for (int i = 0; i < 3; i++) styleToggle(diffBtns[i], i == d, dc[i]);
        sentencePane.setBorder(BorderFactory.createCompoundBorder(
            new NeonBorder(dc[d], 1), BorderFactory.createEmptyBorder(18, 22, 18, 22)));
        progressBar.setColor(dc[d]);
        inputArea.setCaretColor(dc[d]);
        timeLeft = Sentences.DIFF_TIMES[d];
        timerVal.setText(timeLeft + "s");
        loadSentence();
        statusLabel.setText("Difficulty: " + Sentences.DIFF_NAMES[d] + "  \u00b7  Press START");
        statusLabel.setForeground(Theme.TEXT_MUTED);
    }

    private void loadSentence() {
        sentence = Sentences.getRandom(difficulty);
        renderSentence("");
        progressBar.setProgress(0);
    }

    private void startTest() {
        if (countdownTimer != null) countdownTimer.cancel();
        testStarted = false; testFinished = false; mistakes = 0;
        timeLeft = Sentences.DIFF_TIMES[difficulty];
        loadSentence();
        inputArea.setText("");
        inputArea.setEnabled(true);
        inputArea.requestFocus();
        Color[] dc = {Theme.NEON_GREEN, Theme.NEON_BLUE, Theme.NEON_ORANGE};
        inputArea.setBorder(BorderFactory.createCompoundBorder(
            new NeonBorder(dc[difficulty], 1),
            BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        startBtn.setText("\u21ba  RESTART");
        startBtn.setBackground(Theme.NEON_ORANGE);
        wpmVal.setText("0"); accVal.setText("\u2014"); accVal.setForeground(Theme.NEON_BLUE);
        mistakesVal.setText("0"); mistakesVal.setForeground(Theme.NEON_RED);
        timerVal.setText(timeLeft + "s"); timerVal.setForeground(Theme.NEON_ORANGE);
        statusLabel.setText("Start typing  \u00b7  press ENTER when done");
        statusLabel.setForeground(Theme.TEXT_MUTED);
    }

    private void onInput() {
        if (testFinished) return;
        String typed = inputArea.getText();
        if (!testStarted && !typed.isEmpty()) {
            testStarted = true; startTime = System.currentTimeMillis();
            startCountdown();
        }
        mistakes = 0;
        for (int i = 0; i < Math.min(typed.length(), sentence.length()); i++)
            if (typed.charAt(i) != sentence.charAt(i)) mistakes++;
        mistakesVal.setText(String.valueOf(mistakes));
        mistakesVal.setForeground(mistakes == 0 ? Theme.NEON_GREEN : mistakes <= 3 ? Theme.NEON_ORANGE : Theme.NEON_RED);
        renderSentence(typed);
        updateStats(typed);
        progressBar.setProgress((int)(Math.min(1.0, (double)typed.length()/sentence.length())*100));
    }

    private void startCountdown() {
        countdownTimer = new Timer();
        countdownTimer.scheduleAtFixedRate(new TimerTask() {
            @Override public void run() {
                timeLeft--;
                SwingUtilities.invokeLater(() -> {
                    timerVal.setText(timeLeft + "s");
                    if (timeLeft <= 10) timerVal.setForeground(Theme.NEON_RED);
                    if (timeLeft <= 0) { countdownTimer.cancel(); finishTest(inputArea.getText()); }
                });
            }
        }, 1000, 1000);
    }

    private void updateStats(String typed) {
        if (!testStarted || typed.isEmpty()) return;
        double elapsed = (System.currentTimeMillis() - startTime) / 60000.0;
        if (elapsed == 0) return;
        wpmVal.setText(String.valueOf((int)(typed.trim().split("\\s+").length / elapsed)));
        int correct = 0;
        for (int i = 0; i < Math.min(typed.length(), sentence.length()); i++)
            if (typed.charAt(i) == sentence.charAt(i)) correct++;
        int acc = (int)(correct * 100.0 / typed.length());
        accVal.setText(acc + "%");
        accVal.setForeground(acc >= 90 ? Theme.NEON_GREEN : acc >= 70 ? Theme.NEON_ORANGE : Theme.NEON_RED);
    }

    private void finishTest(String typed) {
        if (testFinished) return;
        testFinished = true;
        if (countdownTimer != null) countdownTimer.cancel();
        inputArea.setEnabled(false);
        inputArea.setBorder(BorderFactory.createCompoundBorder(
            new NeonBorder(Theme.NEON_GREEN, 1), BorderFactory.createEmptyBorder(14, 18, 14, 18)));

        double elapsed = (System.currentTimeMillis() - startTime) / 60000.0;
        int words = typed.trim().isEmpty() ? 0 : typed.trim().split("\\s+").length;
        int finalWpm = elapsed > 0 ? (int)(words / elapsed) : 0;
        int correct = 0;
        for (int i = 0; i < Math.min(typed.length(), sentence.length()); i++)
            if (typed.charAt(i) == sentence.charAt(i)) correct++;
        int finalAcc = typed.isEmpty() ? 0 : (int)(correct * 100.0 / typed.length());

        if (finalWpm > bestWpm) {
            bestWpm = finalWpm;
            bestVal.setText(String.valueOf(bestWpm));
            bestVal.setForeground(Theme.NEON_GREEN);
        }
        wpmVal.setText(String.valueOf(finalWpm));
        accVal.setText(finalAcc + "%");
        accVal.setForeground(finalAcc >= 90 ? Theme.NEON_GREEN : finalAcc >= 70 ? Theme.NEON_ORANGE : Theme.NEON_RED);

        String grade; Color gc;
        if      (finalWpm >= 80) { grade = "EXCELLENT! Speed demon!";       gc = Theme.NEON_GREEN;  }
        else if (finalWpm >= 60) { grade = "GREAT JOB! Above average!";     gc = Theme.NEON_GREEN;  }
        else if (finalWpm >= 40) { grade = "GOOD WORK! Keep it up!";        gc = Theme.NEON_BLUE;   }
        else if (finalWpm >= 20) { grade = "KEEP GOING! You got this!";     gc = Theme.NEON_ORANGE; }
        else                     { grade = "PRACTICE DAILY! You'll improve!"; gc = Theme.NEON_RED;  }

        statusLabel.setText(grade + "  \u00b7  Press RESTART to go again.");
        statusLabel.setForeground(gc);
        startBtn.setText("\u21ba  RESTART");
        startBtn.setBackground(Theme.NEON_GREEN);
    }

    private void renderSentence(String typed) {
        StyledDocument doc = sentencePane.getStyledDocument();
        try { doc.remove(0, doc.getLength()); } catch (BadLocationException ignored) {}
        Color[] dc = {Theme.NEON_GREEN, Theme.NEON_BLUE, Theme.NEON_ORANGE};
        Color ac = dc[difficulty];
        for (int i = 0; i < sentence.length(); i++) {
            SimpleAttributeSet a = new SimpleAttributeSet();
            StyleConstants.setFontFamily(a, "Courier New");
            StyleConstants.setFontSize(a, 18);
            if (i < typed.length() && typed.charAt(i) == sentence.charAt(i)) {
                StyleConstants.setForeground(a, Theme.NEON_GREEN);
            } else if (i < typed.length()) {
                StyleConstants.setForeground(a, Theme.NEON_RED);
                StyleConstants.setBackground(a, Theme.alpha(Theme.NEON_RED, 30));
            } else if (i == typed.length()) {
                StyleConstants.setForeground(a, Theme.TEXT_MAIN);
                StyleConstants.setBackground(a, Theme.alpha(ac, 45));
            } else {
                StyleConstants.setForeground(a, Theme.TEXT_DIM);
            }
            try { doc.insertString(doc.getLength(), String.valueOf(sentence.charAt(i)), a); }
            catch (BadLocationException ignored) {}
        }
    }

    private JLabel addStatCard(JPanel parent, String val, String lbl, Color color) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 4)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.SURFACE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Theme.alpha(color, 30));
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel v = new JLabel(val, SwingConstants.CENTER);
        v.setFont(Theme.STAT_LG); v.setForeground(color);
        JLabel l = new JLabel(lbl, SwingConstants.CENTER);
        l.setFont(Theme.MONO_XS); l.setForeground(Theme.TEXT_MUTED);
        card.add(v); card.add(l);
        parent.add(card);
        return v;
    }

    private JButton makeToggle(String text, Color color, boolean selected) {
        JButton btn = new JButton(text);
        btn.setFont(Theme.BTN_SM); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(86, 30));
        styleToggle(btn, selected, color);
        return btn;
    }

    private void styleToggle(JButton btn, boolean selected, Color color) {
        if (selected) { btn.setBackground(color); btn.setForeground(Theme.BG); btn.setBorderPainted(false); }
        else { btn.setBackground(Theme.SURFACE2); btn.setForeground(Theme.TEXT_DIM); btn.setBorder(BorderFactory.createLineBorder(Theme.BORDER_CLR, 1)); }
    }
}
