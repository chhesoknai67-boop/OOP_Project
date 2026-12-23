/** Central place for all game-wide constants (avoids "magic numbers"). */
public final class Config {
    private Config() {}

    public static final double LANE_W     = 2.2;
    public static final double TRACK_HALF = LANE_W * 1.5;
    public static final double SPAWN_Z    = 150;   // how far ahead things appear
    public static final double DESPAWN_Z  = -9;    // behind the camera
    public static final double GRAVITY    = -42;
    public static final double JUMP_V     = 15.5;
    public static final double START_SPEED = 22;
    public static final double MAX_SPEED   = 44;
}
