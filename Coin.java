import java.awt.Color;

/** Spinning collectable coin. */
public class Coin extends GameObject implements Collidable {
    private static final Color RIM = new Color(214, 150, 10);
    private static final Color FACE = new Color(255, 214, 64);
    private static final Color GLOW = new Color(255, 210, 60);
    private double spin = Math.random() * 6;

    public Coin(double x, double y, double z) { super(x, y, z); }

    @Override public void update(double dt, double worldSpeed) {
        super.update(dt, worldSpeed);
        spin += dt * 5;
    }

    @Override public AABB bounds() { return AABB.of(x, y - 0.45, z, 0.9, 0.9, 0.9); }

    @Override public void onCollide(World world) { world.collectCoin(this); }

    @Override public void render(Renderer r) {
        double cy = y + Math.sin(spin * 0.6) * 0.1;
        r.glow(x, cy, z, 0.9, GLOW, 90);
        double squash = Math.max(0.14, Math.abs(Math.cos(spin)));
        r.ellipse(x, cy, z, 0.42, squash, RIM, FACE);
    }
}
