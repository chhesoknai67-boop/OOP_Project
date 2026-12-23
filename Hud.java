import java.awt.*;
import java.awt.geom.Point2D;
import java.util.Random;

/** 2D overlays: score panel, menus, vignette and speed lines. */
public class Hud {
    private static final Color GOLD = new Color(255, 214, 64);

    private Font font(int size, int style) { return new Font(Font.SANS_SERIF, style, Math.max(8, size)); }

    private void text(Graphics2D g, String s, int x, int y, Font f, Color c) {
        g.setFont(f);
        g.setColor(new Color(0, 0, 0, 150));
        g.drawString(s, x + 2, y + 2);
        g.setColor(c);
        g.drawString(s, x, y);
    }

    private void centered(Graphics2D g, String s, int cx, int y, Font f, Color c) {
        int wd = g.getFontMetrics(f).stringWidth(s);
        text(g, s, cx - wd / 2, y, f, c);
    }

    public void drawEffects(Graphics2D g, int w, int h, double speed, double time) {
        if (speed > 26) {
            double k = Math.min(1, (speed - 26) / 18.0);
            Random r = new Random((long) (time * 30));
            g.setStroke(new BasicStroke(2f));
            for (int i = 0; i < 16; i++) {
                double a = r.nextDouble() * Math.PI * 2;
                double d0 = Math.max(w, h) * (0.45 + r.nextDouble() * 0.2);
                double d1 = d0 + Math.max(w, h) * (0.08 + r.nextDouble() * 0.12);
                g.setColor(new Color(255, 255, 255, (int) (50 * k)));
                g.drawLine((int) (w / 2 + Math.cos(a) * d0), (int) (h / 2 + Math.sin(a) * d0 * 0.7),
                           (int) (w / 2 + Math.cos(a) * d1), (int) (h / 2 + Math.sin(a) * d1 * 0.7));
            }
        }
        g.setPaint(new RadialGradientPaint(new Point2D.Float(w / 2f, h / 2f), Math.max(w, h) * 0.75f,
            new float[] { 0f, 0.6f, 1f },
            new Color[] { new Color(0, 0, 0, 0), new Color(0, 0, 0, 0), new Color(0, 0, 0, 150) }));
        g.fillRect(0, 0, w, h);
    }

    public void drawPlaying(Graphics2D g, int w, int h, World world, int best) {
        double s = h / 720.0;
        int px = (int) (20 * s), py = (int) (20 * s);
        g.setColor(new Color(0, 0, 0, 110));
        g.fillRoundRect(px, py, (int) (270 * s), (int) (100 * s), 26, 26);
        text(g, world.getScore() + " pts", px + (int) (18 * s), py + (int) (46 * s),
             font((int) (38 * s), Font.BOLD), Color.WHITE);
        g.setColor(GOLD);
        g.fillOval(px + (int) (18 * s), py + (int) (62 * s), (int) (24 * s), (int) (24 * s));
        text(g, "x " + world.getCoins(), px + (int) (52 * s), py + (int) (84 * s),
             font((int) (26 * s), Font.BOLD), GOLD);

        Font f = font((int) (22 * s), Font.BOLD);
        String b = "BEST " + best;
        int wd = g.getFontMetrics(f).stringWidth(b);
        text(g, b, w - wd - (int) (28 * s), (int) (46 * s), f, Color.WHITE);
        String sp = (int) (world.getSpeed() * 3.6) + " km/h";
        wd = g.getFontMetrics(f).stringWidth(sp);
        text(g, sp, w - wd - (int) (28 * s), (int) (76 * s), f, new Color(160, 230, 255));
    }

    public void drawMenu(Graphics2D g, int w, int h, double time, int best) {
        double s = h / 720.0;
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRect(0, 0, w, h);
        Font tf = font((int) (88 * s), Font.BOLD);
        g.setFont(tf);
        String title = "SUBWAY RUSH 3D";
        int tw = g.getFontMetrics().stringWidth(title);
        int ty = (int) (h * 0.30);
        g.setColor(new Color(0, 0, 0, 170));
        g.drawString(title, w / 2 - tw / 2 + 4, ty + 4);
        g.setPaint(new GradientPaint(0, ty - (int) (70 * s), new Color(255, 230, 120),
                                     0, ty, new Color(255, 90, 120)));
        g.drawString(title, w / 2 - tw / 2, ty);

        if ((int) (time * 2) % 2 == 0)
            centered(g, "PRESS  ENTER  TO  START", w / 2, (int) (h * 0.45), font((int) (32 * s), Font.BOLD), Color.WHITE);

        Font cf = font((int) (22 * s), Font.PLAIN);
        String[] lines = { "<- ->  /  A D   change lane", "UP  /  W  /  SPACE   jump over barriers",
                           "DOWN  /  S   slide under bars  (fast-fall in air)", "P   pause",
                           "Trains can't be jumped - dodge them!" };
        int y = (int) (h * 0.55);
        for (String l : lines) { centered(g, l, w / 2, y, cf, new Color(235, 235, 245)); y += (int) (34 * s); }
        if (best > 0) centered(g, "Best score: " + best, w / 2, y + (int) (20 * s), font((int) (24 * s), Font.BOLD), GOLD);
    }

    public void drawPaused(Graphics2D g, int w, int h) {
        g.setColor(new Color(0, 0, 0, 140));
        g.fillRect(0, 0, w, h);
        double s = h / 720.0;
        centered(g, "PAUSED", w / 2, h / 2, font((int) (80 * s), Font.BOLD), Color.WHITE);
        centered(g, "press P to resume", w / 2, h / 2 + (int) (50 * s), font((int) (26 * s), Font.PLAIN), Color.LIGHT_GRAY);
    }

    public void drawGameOver(Graphics2D g, int w, int h, World world, int best, double time) {
        double s = h / 720.0;
        g.setColor(new Color(60, 0, 10, 150));
        g.fillRect(0, 0, w, h);
        centered(g, "CRASHED!", w / 2, (int) (h * 0.32), font((int) (92 * s), Font.BOLD), new Color(255, 90, 100));
        centered(g, "Score  " + world.getScore(), w / 2, (int) (h * 0.46), font((int) (46 * s), Font.BOLD), Color.WHITE);
        centered(g, world.getCoins() + " coins   |   " + (int) world.getDistance() + " m",
                 w / 2, (int) (h * 0.53), font((int) (26 * s), Font.PLAIN), GOLD);
        centered(g, "Best  " + best, w / 2, (int) (h * 0.60), font((int) (30 * s), Font.BOLD), new Color(160, 230, 255));
        if ((int) (time * 2) % 2 == 0)
            centered(g, "PRESS ENTER TO RUN AGAIN", w / 2, (int) (h * 0.72), font((int) (30 * s), Font.BOLD), Color.WHITE);
    }
}
