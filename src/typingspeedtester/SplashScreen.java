package typingspeedtester;

import javax.swing.*;
import java.awt.*;

public class SplashScreen extends JWindow {

    private float alpha       = 0f;
    private int   dotCount    = 0;
    private int   barProgress = 0;
    private Timer fadeTimer, dotTimer, barTimer;

    public SplashScreen() {
        setSize(560, 320);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                // Background
                g2.setColor(Theme.BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                // Subtle grid lines
                g2.setColor(new Color(255, 255, 255, 6));
                for (int x = 0; x < getWidth(); x += 30)
                    g2.drawLine(x, 0, x, getHeight());
                for (int y = 0; y < getHeight(); y += 30)
                    g2.drawLine(0, y, getWidth(), y);

                // Glow behind title
                g2.setColor(Theme.alpha(Theme.NEON_GREEN, 18));
                g2.fillOval(getWidth()/2 - 120, 20, 240, 120);

                // Border glow
                g2.setColor(Theme.alpha(Theme.NEON_GREEN, 40));
                g2.setStroke(new BasicStroke(4));
                g2.drawRoundRect(2, 2, getWidth()-5, getHeight()-5, 20, 20);
                g2.setColor(Theme.NEON_GREEN);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 20, 20);

                // Title
                g2.setFont(new Font("Courier New", Font.BOLD, 64));
                FontMetrics fm = g2.getFontMetrics();
                String t = "TYPEX";
                int tx = (getWidth() - fm.stringWidth(t)) / 2;
                // Shadow
                g2.setColor(Theme.alpha(Theme.NEON_GREEN, 40));
                g2.drawString(t, tx + 3, 108);
                // Main
                g2.setColor(Theme.NEON_GREEN);
                g2.drawString(t, tx, 105);

                // Tagline
                g2.setFont(new Font("Courier New", Font.PLAIN, 13));
                g2.setColor(Theme.NEON_BLUE);
                String sub = "speed  \u00b7  accuracy  \u00b7  focus  \u00b7  compete";
                fm = g2.getFontMetrics();
                g2.drawString(sub, (getWidth() - fm.stringWidth(sub)) / 2, 133);

                // Progress bar track
                int bw = 380, bh = 7, bx = (getWidth()-bw)/2, by = 195;
                g2.setColor(Theme.SURFACE3);
                g2.fillRoundRect(bx, by, bw, bh, bh, bh);

                // Progress bar fill
                int fw = (int)(bw * barProgress / 100.0);
                if (fw > 0) {
                    GradientPaint gp = new GradientPaint(bx, by, Theme.NEON_GREEN, bx+bw, by, Theme.NEON_BLUE);
                    g2.setPaint(gp);
                    g2.fillRoundRect(bx, by, fw, bh, bh, bh);
                    // Glow tip
                    g2.setColor(Theme.alpha(Theme.NEON_GREEN, 100));
                    g2.fillOval(bx + fw - bh, by - 2, bh + 4, bh + 4);
                }

                // Percentage
                g2.setFont(new Font("Courier New", Font.BOLD, 11));
                g2.setColor(Theme.TEXT_DIM);
                String pct = barProgress + "%";
                fm = g2.getFontMetrics();
                g2.drawString(pct, (getWidth() - fm.stringWidth(pct)) / 2, 220);

                // Loading dots
                g2.setFont(new Font("Courier New", Font.PLAIN, 11));
                g2.setColor(Theme.TEXT_MUTED);
                String ld = "Initializing" + ".".repeat(dotCount);
                fm = g2.getFontMetrics();
                g2.drawString(ld, (getWidth() - fm.stringWidth(ld)) / 2, 242);

                // Version
                g2.setFont(new Font("Courier New", Font.PLAIN, 10));
                g2.setColor(new Color(50, 50, 70));
                g2.drawString("v4.0", getWidth() - 44, getHeight() - 12);
            }
        };
        panel.setBackground(Theme.BG);
        add(panel);
        setVisible(true);

        fadeTimer = new Timer(20, e -> {
            alpha = Math.min(1f, alpha + 0.05f);
            panel.repaint();
            if (alpha >= 1f) ((Timer)e.getSource()).stop();
        });
        fadeTimer.start();

        dotTimer = new Timer(360, e -> { dotCount = (dotCount+1)%4; panel.repaint(); });
        dotTimer.start();

        barTimer = new Timer(16, e -> {
            barProgress = Math.min(100, barProgress + 1);
            panel.repaint();
            if (barProgress >= 100) {
                ((Timer)e.getSource()).stop();
                dotTimer.stop();
                new Timer(500, ev -> {
                    ((Timer)ev.getSource()).stop();
                    dispose();
                    new HomeScreen();
                }) {{ setRepeats(false); start(); }};
            }
        });
        barTimer.start();
    }
}
