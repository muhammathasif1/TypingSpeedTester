package typingspeedtester;

import javax.swing.border.AbstractBorder;
import javax.swing.*;
import java.awt.*;

public class NeonBorder extends AbstractBorder {
    private Color color;
    private final int thickness;

    public NeonBorder(Color c, int t) { this.color = c; this.thickness = t; }
    public void setColor(Color c) { this.color = c; }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // Outer glow
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 35));
        g2.setStroke(new BasicStroke(5));
        g2.drawRoundRect(x+1, y+1, w-3, h-3, 8, 8);
        // Mid glow
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 70));
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawRoundRect(x+1, y+1, w-3, h-3, 8, 8);
        // Sharp line
        g2.setColor(color);
        g2.setStroke(new BasicStroke(thickness));
        g2.drawRoundRect(x, y, w-1, h-1, 8, 8);
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(thickness+3, thickness+3, thickness+3, thickness+3);
    }
}

class NeonProgressBar extends JPanel {
    private int   progress = 0;
    private Color color;

    public NeonProgressBar(Color c) {
        this.color = c;
        setBackground(new Color(20, 20, 32));
    }

    public void setProgress(int p) { this.progress = Math.max(0, Math.min(100, p)); repaint(); }
    public void setColor(Color c)  { this.color = c; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int fw = (int)(getWidth() * (progress / 100.0));
        // Track
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 25));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        // Fill with gradient
        if (fw > 0) {
            GradientPaint gp = new GradientPaint(0, 0, Theme.alpha(color, 180), fw, 0, color);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, fw, getHeight(), getHeight(), getHeight());
            // Glow tip
            g2.setColor(Theme.alpha(color, 120));
            g2.fillOval(fw - getHeight(), 0, getHeight(), getHeight());
        }
    }
}
