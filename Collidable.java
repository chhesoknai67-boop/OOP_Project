/** Anything the player can bump into. Each implementer decides what a hit means. */
public interface Collidable {
    AABB bounds();
    void onCollide(World world);
}
