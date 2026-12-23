import java.awt.Color;

/** Short-lived visual effect (dust, sparkles, crash debris). */
public class Particle extends GameObject {
    private double vx, vy, vz, life;
    private final double maxLife, size, gravity;
    private final Color color;

    public Particle(double x, double y, double z, double vx, double vy, double vz,
                    double life, double size, double gravity, Color color) {
        super(x, y, z);
        this.vx = vx; this.vy = vy; this.vz = vz;
        this.life = life; this.maxLife = life;
        this.size = size; this.gravity = gravity; this.color = color;
    }

    @Override public void update(double dt, double worldSpeed) {
        life -= dt;
        if (life <= 0 || z < Config.DESPAWN_Z) { alive = false; return; }
        x += vx * dt; y += vy * dt; z += vz * dt - worldSpeed * dt;
        vy -= gravity * dt;
        if (y < 0.03) { y = 0.03; vy = -vy * 0.4; vx *= 0.8; }
    }

    @Override public void render(Renderer r) {
        double k = Math.max(0, life / maxLife);
        r.disc(x, y, z, size * (0.4 + 0.6 * k), ColorUtil.alpha(color, (int) (255 * k)));
    }
}
