import java.awt.Color;

/** High beam across a lane - SLIDE under it. */
public class OverheadBar extends Obstacle {
    private static final Color POST = new Color(96, 100, 112);
    private static final Color BEAM = new Color(200, 40, 52);
    private static final Color WHITE = new Color(240, 240, 244);

    public OverheadBar(int lane, double nearZ) { super(lane, nearZ, 0.5); }

    @Override public AABB bounds() { return AABB.of(x, 1.4, z, 2.0, 1.0, depth); }

    @Override public void render(Renderer r) {
        r.groundShadow(x, z, 1.0, 0.5, 60);
        r.box(x - 1.0, 0, z, 0.2, 2.4, 0.3, POST);
        r.box(x + 1.0, 0, z, 0.2, 2.4, 0.3, POST);
        r.box(x, 1.45, z, 2.2, 0.95, depth, BEAM);
        r.stripesFront(x - 1.1, x + 1.1, 1.5, 2.35, z - depth / 2 - 0.01, r.lit(WHITE), 9, 0.25);
    }
}
