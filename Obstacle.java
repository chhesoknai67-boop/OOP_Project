/** Abstract parent of everything that kills you. Subclasses supply shape and look. */
public abstract class Obstacle extends GameObject implements Collidable {
    protected final int lane;
    protected final double depth;

    /** nearZ is where the front edge of the obstacle starts. */
    protected Obstacle(int lane, double nearZ, double depth) {
        super(lane * Config.LANE_W, 0, nearZ + depth / 2);
        this.lane = lane;
        this.depth = depth;
    }

    public double getDepth() { return depth; }

    @Override protected double extent() { return depth / 2; }

    @Override public void onCollide(World world) { world.crash(); }
}
