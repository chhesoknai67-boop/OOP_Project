import java.awt.Color;

/** A colour theme for the whole scene. The game blends between palettes as you run. */
public final class Palette {
    public final Color skyTop, skyBottom, sun, track, trackAlt, ground;
    public final double stars;  // 0..1 how many stars / lit windows
    public final double light;  // 0..1 brightness multiplier for 3D objects

    public Palette(Color skyTop, Color skyBottom, Color sun, Color track, Color trackAlt,
                   Color ground, double stars, double light) {
        this.skyTop = skyTop; this.skyBottom = skyBottom; this.sun = sun;
        this.track = track; this.trackAlt = trackAlt; this.ground = ground;
        this.stars = stars; this.light = light;
    }

    public static final Palette DAY = new Palette(
        new Color(64, 148, 240), new Color(200, 228, 255), new Color(255, 252, 225),
        new Color(104, 106, 116), new Color(94, 96, 106), new Color(112, 140, 118), 0.0, 1.0);
    public static final Palette DUSK = new Palette(
        new Color(46, 30, 110), new Color(255, 152, 104), new Color(255, 214, 140),
        new Color(84, 76, 96), new Color(74, 66, 86), new Color(66, 56, 78), 0.22, 0.82);
    public static final Palette NIGHT = new Palette(
        new Color(6, 8, 30), new Color(34, 42, 96), new Color(226, 234, 255),
        new Color(44, 48, 68), new Color(38, 42, 60), new Color(22, 26, 44), 1.0, 0.5);
    public static final Palette NEON = new Palette(
        new Color(18, 0, 54), new Color(214, 44, 150), new Color(255, 90, 210),
        new Color(52, 26, 90), new Color(44, 20, 78), new Color(30, 12, 52), 0.6, 0.62);

    private static final Palette[] CYCLE = { DUSK, NIGHT, NEON, DAY };

    public Palette mix(Palette o, double t) {
        return new Palette(
            ColorUtil.mix(skyTop, o.skyTop, t), ColorUtil.mix(skyBottom, o.skyBottom, t),
            ColorUtil.mix(sun, o.sun, t), ColorUtil.mix(track, o.track, t),
            ColorUtil.mix(trackAlt, o.trackAlt, t), ColorUtil.mix(ground, o.ground, t),
            stars + (o.stars - stars) * t, light + (o.light - light) * t);
    }

    /** Palette for a given distance run: changes every 1500 m with a smooth blend. */
    public static Palette forDistance(double distance) {
        double phase = distance / 1500.0;
        int i = (int) Math.floor(phase);
        double f = phase - i;
        double t = ColorUtil.clamp((f - 0.7) / 0.3, 0, 1);
        t = t * t * (3 - 2 * t);
        return CYCLE[i % CYCLE.length].mix(CYCLE[(i + 1) % CYCLE.length], t);
    }
}
