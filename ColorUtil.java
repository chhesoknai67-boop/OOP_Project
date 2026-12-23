import java.awt.Color;

public final class ColorUtil {
    private ColorUtil() {}

    public static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    private static int c255(double v) {
        return (int) Math.max(0, Math.min(255, Math.round(v)));
    }

    public static Color mix(Color a, Color b, double t) {
        t = clamp(t, 0, 1);
        return new Color(
            c255(a.getRed()   + (b.getRed()   - a.getRed())   * t),
            c255(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
            c255(a.getBlue()  + (b.getBlue()  - a.getBlue())  * t),
            a.getAlpha());
    }

    public static Color scale(Color c, double f) {
        return new Color(c255(c.getRed() * f), c255(c.getGreen() * f),
                         c255(c.getBlue() * f), c.getAlpha());
    }

    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) clamp(a, 0, 255));
    }
}
