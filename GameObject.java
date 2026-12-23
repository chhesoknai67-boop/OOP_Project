/**
 * Base class of everything that lives in the 3D world.
 * Subclasses override render() (and optionally update()) - this is polymorphism in action.
 */
public abstract class GameObject {
    protected double x, y, z;
    protected boolean alive = true;

    protected GameObject(double x, double y, double z) {
        this.x = x; this.y = y; this.z = z;
    }

    /** By default objects just drift toward the player as the world scrolls. */
    public void update(double dt, double worldSpeed) {
        z -= worldSpeed * dt;
        if (z + extent() < Config.DESPAWN_Z) alive = false;
    }

    /** Half-length along Z (used for despawning long objects like trains). */
    protected double extent() { return 0; }

    public abstract void render(Renderer r);

    /** Foreground objects return true (always anti-aliased); big scenery returns false (faster). */
    public boolean highQuality() { return true; }

    public double sortZ() { return z; }
    public boolean isAlive() { return alive; }
    public void kill() { alive = false; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
}
