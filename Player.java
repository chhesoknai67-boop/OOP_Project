import java.awt.Color;

/** The runner. Encapsulates lane switching, jumping, sliding and the blocky character model. */
public class Player extends GameObject {
    private static final Color HOODIE = new Color(232, 64, 86);
    private static final Color PANTS = new Color(38, 58, 128);
    private static final Color SHOE = new Color(245, 245, 250);
    private static final Color SKIN = new Color(242, 190, 150);
    private static final Color CAP = new Color(28, 200, 200);
    private static final Color PACK = new Color(255, 190, 20);

    private int lane;
    private double vy, runCycle, slideTimer;
    private boolean sliding, visible = true;

    public Player() { super(0, 0, 0); }

    public void reset() {
        lane = 0; x = 0; y = 0; vy = 0; runCycle = 0;
        sliding = false; slideTimer = 0; visible = true;
    }

    // ---- input actions
    public void moveLeft()  { lane = Math.max(-1, lane - 1); }
    public void moveRight() { lane = Math.min(1, lane + 1); }
    public void jump() {
        if (onGround() && visible) { vy = Config.JUMP_V; sliding = false; }
    }
    public void slide() {
        if (onGround()) { sliding = true; slideTimer = 0.65; }
        else vy = -32;                       // fast-fall
    }

    public boolean onGround() { return y <= 0.001; }
    public void setVisible(boolean v) { visible = v; }

    public AABB bounds() { return AABB.of(x, y, z, 0.7, sliding ? 0.7 : 1.9, 0.6); }

    @Override public void update(double dt, double worldSpeed) {
        x += (lane * Config.LANE_W - x) * Math.min(1, dt * 16);
        runCycle += dt * (9 + worldSpeed * 0.15);
        if (slideTimer > 0) {
            slideTimer -= dt;
            if (slideTimer <= 0) sliding = false;
        }
        if (!onGround() || vy > 0) {
            vy += Config.GRAVITY * dt;
            y += vy * dt;
            if (y <= 0) { y = 0; vy = 0; }
        }
    }

    @Override public void render(Renderer r) {
        if (!visible) return;
        r.groundShadow(x, z, 0.7, 0.6, (int) (120 / (1 + y * 1.2)));
        if (sliding && onGround()) { renderSlide(r); return; }

        boolean air = !onGround();
        double s = air ? 0.7 : Math.sin(runCycle);
        double c = air ? 0 : Math.cos(runCycle);
        double bob = air ? 0 : Math.abs(s) * 0.07;
        double lift1 = air ? 0.25 : Math.max(0, c) * 0.2;
        double lift2 = air ? 0.0 : Math.max(0, -c) * 0.2;
        double lz1 = s * 0.38, lz2 = -s * 0.38;

        // legs (far one first)
        if (lz1 > lz2) { leg(r, -0.2, lift1, lz1); leg(r, 0.2, lift2, lz2); }
        else           { leg(r, 0.2, lift2, lz2); leg(r, -0.2, lift1, lz1); }

        r.box(x, y + 0.85 + bob, z, 0.76, 0.85, 0.44, HOODIE);                 // torso
        double as = air ? -0.7 : s;                                            // arms
        arm(r, -0.55, bob, -as * 0.3);
        arm(r, 0.55, bob, as * 0.3);
        r.box(x, y + 1.7 + bob, z, 0.5, 0.5, 0.5, SKIN);                       // head
        r.box(x, y + 1.84 + bob, z - 0.02, 0.58, 0.42, 0.54, CAP);             // cap
        r.box(x, y + 0.9 + bob, z - 0.36, 0.62, 0.72, 0.26, PACK);             // backpack
    }

    private void leg(Renderer r, double dx, double lift, double dz) {
        r.box(x + dx, y + lift, z + dz, 0.32, 0.85, 0.34, PANTS);
        r.box(x + dx, y + lift, z + dz - 0.05, 0.34, 0.14, 0.5, SHOE);
    }

    private void arm(Renderer r, double dx, double bob, double dz) {
        r.box(x + dx, y + 0.95 + bob, z + dz, 0.2, 0.7, 0.26, HOODIE);
        r.box(x + dx, y + 0.85 + bob, z + dz, 0.2, 0.14, 0.26, SKIN);
    }

    private void renderSlide(Renderer r) {
        r.box(x, y + 0.1, z + 0.75, 0.62, 0.32, 0.8, PANTS);
        r.box(x, y + 0.1, z + 1.2, 0.6, 0.28, 0.3, SHOE);
        r.box(x, y + 0.12, z + 0.05, 0.78, 0.5, 0.9, HOODIE);
        r.box(x, y + 0.2, z - 0.55, 0.46, 0.46, 0.46, SKIN);
        r.box(x, y + 0.38, z - 0.57, 0.5, 0.16, 0.5, CAP);
    }
}
