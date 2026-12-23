/** Axis-aligned bounding box used for collision detection. */
public final class AABB {
    public final double minX, maxX, minY, maxY, minZ, maxZ;

    public AABB(double minX, double maxX, double minY, double maxY, double minZ, double maxZ) {
        this.minX = minX; this.maxX = maxX;
        this.minY = minY; this.maxY = maxY;
        this.minZ = minZ; this.maxZ = maxZ;
    }

    /** Box centred on (cx, cz) horizontally, standing on height y. */
    public static AABB of(double cx, double y, double cz, double w, double h, double d) {
        return new AABB(cx - w / 2, cx + w / 2, y, y + h, cz - d / 2, cz + d / 2);
    }

    public boolean intersects(AABB o) {
        return minX < o.maxX && maxX > o.minX
            && minY < o.maxY && maxY > o.minY
            && minZ < o.maxZ && maxZ > o.minZ;
    }
}
