import java.awt.Color;

/** Big subway train - cannot be jumped, change lanes! */
public class Train extends Obstacle {
    private static final Color[] LIVERY = {
        new Color(44, 120, 200), new Color(214, 70, 60),
        new Color(40, 160, 110), new Color(232, 150, 30) };
    private static final Color DARK = new Color(30, 32, 40);
    private static final Color GLASS = new Color(30, 45, 70);
    private static final Color WIN_DAY = new Color(150, 200, 232);
    private static final Color WIN_NIGHT = new Color(255, 226, 150);
    private static final Color LAMP = new Color(255, 242, 176);
    private static final double W = 2.0, H = 3.4;

    private final Color body;

    public Train(int lane, double nearZ, double depth, int style) {
        super(lane, nearZ, depth);
        body = LIVERY[Math.floorMod(style, LIVERY.length)];
    }

    @Override public AABB bounds() { return AABB.of(x, 0, z, W, H, depth); }

    @Override public void render(Renderer r) {
        r.groundShadow(x, z, 1.4, depth / 2, 70);
        r.box(x, 0, z, 1.8, 0.3, depth, DARK);                          // undercarriage
        r.box(x, 0.25, z, W, 3.0, depth, body);                         // main body
        r.box(x, 3.2, z, 1.6, 0.2, depth - 0.4, ColorUtil.scale(body, 0.75)); // roof

        double zf = z - depth / 2 - 0.02;
        boolean night = r.isNight();

        // front: windshield, lamps, stripe
        r.quad(GLASS, x - 0.75, 1.7, zf, x + 0.75, 1.7, zf, x + 0.75, 2.9, zf, x - 0.75, 2.9, zf);
        r.quad(r.lit(Color.WHITE), x - 0.95, 1.2, zf, x + 0.95, 1.2, zf, x + 0.95, 1.45, zf, x - 0.95, 1.45, zf);
        for (int s = -1; s <= 1; s += 2) {
            double lx = x + s * 0.7;
            r.quad(LAMP, lx - 0.17, 0.6, zf, lx + 0.17, 0.6, zf, lx + 0.17, 0.95, zf, lx - 0.17, 0.95, zf);
            if (night) r.glow(lx, 0.78, zf, 1.6, LAMP, 120);
        }

        // sides (only the one facing the camera)
        double sideX;
        if (r.camX() < x - W / 2) sideX = x - W / 2 - 0.02;
        else if (r.camX() > x + W / 2) sideX = x + W / 2 + 0.02;
        else return;

        double zStart = z - depth / 2;
        r.quad(r.lit(Color.WHITE), sideX, 0.9, zStart, sideX, 0.9, zStart + depth,
               sideX, 1.2, zStart + depth, sideX, 1.2, zStart);
        int n = (int) ((depth - 2) / 2.6);
        Color win = night ? WIN_NIGHT : r.lit(WIN_DAY);
        for (int i = 0; i < n; i++) {
            double za = zStart + 1.2 + i * 2.6, zb = za + 1.8;
            r.quad(win, sideX, 1.7, za, sideX, 1.7, zb, sideX, 2.7, zb, sideX, 2.7, za);
        }
    }
}
