package typingspeedtester;

import java.awt.*;

public class Theme {
    // Core backgrounds
    public static final Color BG         = new Color(8, 8, 12);
    public static final Color SURFACE    = new Color(16, 16, 24);
    public static final Color SURFACE2   = new Color(24, 24, 36);
    public static final Color SURFACE3   = new Color(32, 32, 48);
    public static final Color BORDER_CLR = new Color(48, 48, 72);

    // Neon accents
    public static final Color NEON_GREEN  = new Color(0, 255, 140);
    public static final Color NEON_BLUE   = new Color(0, 180, 255);
    public static final Color NEON_ORANGE = new Color(255, 150, 0);
    public static final Color NEON_RED    = new Color(255, 60, 80);
    public static final Color NEON_PURPLE = new Color(170, 80, 255);
    public static final Color NEON_PINK   = new Color(255, 80, 180);

    // Text
    public static final Color TEXT_MAIN  = new Color(220, 220, 235);
    public static final Color TEXT_MUTED = new Color(85, 85, 110);
    public static final Color TEXT_DIM   = new Color(130, 130, 158);

    // Special
    public static final Color GOLD   = new Color(255, 210, 0);
    public static final Color SILVER = new Color(185, 185, 200);
    public static final Color BRONZE = new Color(200, 120, 40);

    public static final Color[] PLAYER_COLORS = {
        NEON_GREEN, NEON_BLUE, NEON_ORANGE, NEON_PURPLE
    };

    // Fonts
    public static final Font TITLE    = new Font("Courier New", Font.BOLD, 28);
    public static final Font HEADING  = new Font("Courier New", Font.BOLD, 18);
    public static final Font MONO_LG  = new Font("Courier New", Font.PLAIN, 18);
    public static final Font MONO_MD  = new Font("Courier New", Font.PLAIN, 14);
    public static final Font MONO_SM  = new Font("Courier New", Font.PLAIN, 12);
    public static final Font MONO_XS  = new Font("Courier New", Font.PLAIN, 10);
    public static final Font STAT_XL  = new Font("Courier New", Font.BOLD, 38);
    public static final Font STAT_LG  = new Font("Courier New", Font.BOLD, 28);
    public static final Font STAT_MD  = new Font("Courier New", Font.BOLD, 20);
    public static final Font BTN      = new Font("Courier New", Font.BOLD, 13);
    public static final Font BTN_SM   = new Font("Courier New", Font.BOLD, 11);

    // Helper: semi-transparent version of a color
    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }
}
