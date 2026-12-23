import java.awt.Color;

/** Scenery tower beside the track, with lit windows at night. */
public class Building extends GameObject {
    private static final Color[] TINTS = {
        new Color(88, 98, 128), new Color(120, 96, 110), new Color(76, 110, 120),
        new Color(130, 120, 100), new Color(96, 88, 140), new Color(70, 80, 96) };
    private static final Color LIT = new Color(255, 214, 130);
    private static final Color LIT2 = new Color(255, 180, 100);
    private static final Color DARK = new Color(24, 28, 44);
    private static final Color GLASS_A = new Color(150, 190, 225);
    private static final Color GLASS_B = new Color(120, 165, 205);

    private final double w, h, d;
    private final int side, seed;
    private final Color color;

    public Building(double x, double z, double w, double h, double d, int side, int seed) {
        super(x, 0, z);
        this.w = w; this.h = h; this.d = d; this.side = side; this.seed = seed;
        this.color = TINTS[Math.floorMod(seed, TINTS.length)];
    }

    public double getDepth() { return d; }

    @Override public boolean highQuality() { return false; }

    @Override protected double extent() { return d / 2; }

    private Color windowColor(Renderer r, boolean night, int i, int j) {
        int hash = Math.floorMod(seed * 31 + i * 17 + j * 13, 100);
        if (night) return hash < 55 ? (hash % 2 == 0 ? LIT : LIT2) : DARK;
        return r.lit(hash % 2 == 0 ? GLASS_A : GLASS_B);
    }

    @Override public void render(Renderer r) {
        r.box(x, 0, z, w, h, d, color);
        r.box(x - side * w * 0.15, h, z, w * 0.35, 1.4, d * 0.4, ColorUtil.scale(color, 0.8));
        if (z - d / 2 > 85) return;

        boolean night = r.isNight();
        int rows = Math.min(9, (int) ((h - 2) / 3.0));

        // face toward the track
        double fx = x - side * (w / 2) - side * 0.03;
        int cols = (int) ((d - 1) / 2.4);
        double z0 = z - d / 2 + 0.9;
        for (int i = 0; i < rows; i++) {
            double ya = 1.6 + i * 3.0;
            for (int j = 0; j < cols; j++) {
                double za = z0 + j * 2.4;
                r.quad(windowColor(r, night, i, j), fx, ya, za, fx, ya, za + 1.3,
                       fx, ya + 1.7, za + 1.3, fx, ya + 1.7, za);
            }
        }

        // face toward the camera
        if (r.camZ() < z - d / 2) {
            double zf = z - d / 2 - 0.03, xs = x - w / 2 + 0.9;
            int cols2 = (int) ((w - 1) / 2.4);
            for (int i = 0; i < rows; i++) {
                double ya = 1.6 + i * 3.0;
                for (int j = 0; j < cols2; j++) {
                    double xa = xs + j * 2.4;
                    r.quad(windowColor(r, night, i, j + 7), xa, ya, zf, xa + 1.3, ya, zf,
                           xa + 1.3, ya + 1.7, zf, xa, ya + 1.7, zf);
                }
            }
        }
    }
}
