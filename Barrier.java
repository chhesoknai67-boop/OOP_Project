import java.awt.Color;

/** Low construction barrier - JUMP over it. */
public class Barrier extends Obstacle {
    private static final Color BODY = new Color(46, 48, 60);
    private static final Color STRIPE = new Color(255, 196, 0);
    private static final double W = 1.9, H = 1.0;

    public Barrier(int lane, double nearZ) { super(lane, nearZ, 0.8); }

    @Override public AABB bounds() { return AABB.of(x, 0, z, W, H, depth); }

    @Override public void render(Renderer r) {
        r.groundShadow(x, z, W * 0.6, 0.7, 70);
        r.box(x, 0, z, W, H, depth, BODY);
        r.stripesFront(x - W / 2, x + W / 2, 0.08, H - 0.08, z - depth / 2 - 0.01,
                       r.lit(STRIPE), 9, 0.25);
    }
}
