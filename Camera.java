/** A simple pinhole perspective camera that looks down the track from behind the player. */
public class Camera {
    public static final double NEAR = 0.4;

    private double x = 0;
    private final double y = 4.3, z = -8.0;
    private final double pitch = 0.20;
    private final double cosP = Math.cos(pitch), sinP = Math.sin(pitch);
    private double focal = 720;
    private int cx = 640, cy = 400;

    public void resize(int w, int h) {
        focal = h * 1.0;
        cx = w / 2;
        cy = (int) (h * 0.56);
    }

    /** Smoothly slide sideways to follow the player. */
    public void follow(double targetX, double dt) {
        x += (targetX * 0.65 - x) * Math.min(1, dt * 6);
    }

    /** World -> camera space: out = {right, up, depth}. */
    public void toCamera(double wx, double wy, double wz, double[] out) {
        double dx = wx - x, dy = wy - y, dz = wz - z;
        out[0] = dx;
        out[1] = dy * cosP + dz * sinP;
        out[2] = -dy * sinP + dz * cosP;
    }

    /** World -> screen: out = {sx, sy, depth}. Returns false if behind the near plane. */
    public boolean project(double wx, double wy, double wz, double[] out) {
        toCamera(wx, wy, wz, out);
        if (out[2] < NEAR) return false;
        double s = focal / out[2];
        out[0] = cx + out[0] * s;
        out[1] = cy - out[1] * s;
        return true;
    }

    public double horizonY() { return cy - Math.tan(pitch) * focal; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public double getFocal() { return focal; }
    public int getCx() { return cx; }
    public int getCy() { return cy; }
}
