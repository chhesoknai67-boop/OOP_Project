import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.util.Random;

/**
 * Tiny software 3D engine on top of Java2D: perspective projection, near-plane clipping,
 * face lighting, distance fog, glow, shadows and the animated sky / ground.
 */
public class Renderer {
    private static final double FOG_START = 28, FOG_END = 150;
    private static final long AA_AREA_LIMIT = 4000;   // px^2
    private boolean aaOn = true;
    private boolean highQuality = false;   // true = always anti-alias (set per object)

    private final Camera cam;
    private Graphics2D g;
    private Palette pal = Palette.DUSK;
    private int w, h;

    private final double[] tmp = new double[3], tmp2 = new double[3], tmp3 = new double[3];
    private final double[] cxv = new double[8], cyv = new double[8], cdv = new double[8];
    private final double[] oxv = new double[8], oyv = new double[8], odv = new double[8];
    private final int[] sx = new int[8], sy = new int[8];

    private final float[] starX = new float[150], starY = new float[150], starP = new float[150];
    private final int[][] skyline = new int[2][64];

    public Renderer(Camera cam) {
        this.cam = cam;
        Random r = new Random(7);
        for (int i = 0; i < starX.length; i++) {
            starX[i] = r.nextFloat(); starY[i] = r.nextFloat(); starP[i] = r.nextFloat();
        }
        for (int l = 0; l < 2; l++)
            for (int i = 0; i < 64; i++) skyline[l][i] = 20 + r.nextInt(l == 0 ? 70 : 110);
    }

    public void begin(Graphics2D g, Palette pal, int w, int h) {
        this.g = g; this.pal = pal; this.w = w; this.h = h;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        aaOn = true;
        cam.resize(w, h);
    }

    /** Objects the player looks at closely ask for full anti-aliasing. */
    public void setHighQuality(boolean hq) { highQuality = hq; }

    public Palette getPalette() { return pal; }
    public boolean isNight() { return pal.stars > 0.15; }
    public double camX() { return cam.getX(); }
    public double camZ() { return cam.getZ(); }
    public Color lit(Color c) { return ColorUtil.scale(c, pal.light); }

    // ------------------------------------------------------------------ primitives

    public Color fog(Color c, double depth) {
        double t = ColorUtil.clamp((depth - FOG_START) / (FOG_END - FOG_START), 0, 1);
        if (t <= 0) return c;
        t = t * t * (3 - 2 * t);
        return ColorUtil.mix(c, pal.skyBottom, t);
    }


    private void aa(boolean on) {
        if (on != aaOn) {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                on ? RenderingHints.VALUE_ANTIALIAS_ON : RenderingHints.VALUE_ANTIALIAS_OFF);
            aaOn = on;
        }
    }

    /** Sutherland-Hodgman clip against the camera near plane. */
    private int clip(int n) {
        int m = 0;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            boolean ain = cdv[i] >= Camera.NEAR, bin = cdv[j] >= Camera.NEAR;
            if (ain) { oxv[m] = cxv[i]; oyv[m] = cyv[i]; odv[m] = cdv[i]; m++; }
            if (ain != bin) {
                double t = (Camera.NEAR - cdv[i]) / (cdv[j] - cdv[i]);
                oxv[m] = cxv[i] + (cxv[j] - cxv[i]) * t;
                oyv[m] = cyv[i] + (cyv[j] - cyv[i]) * t;
                odv[m] = Camera.NEAR; m++;
            }
        }
        return m;
    }

    private void fillQuad(Color c, boolean fogged, double[] p) {
        double dsum = 0;
        for (int i = 0; i < 4; i++) {
            cam.toCamera(p[i * 3], p[i * 3 + 1], p[i * 3 + 2], tmp);
            cxv[i] = tmp[0]; cyv[i] = tmp[1]; cdv[i] = tmp[2]; dsum += tmp[2];
        }
        int m = clip(4);
        if (m < 3) return;
        double f = cam.getFocal();
        for (int k = 0; k < m; k++) {
            double s = f / odv[k];
            sx[k] = (int) Math.round(cam.getCx() + oxv[k] * s);
            sy[k] = (int) Math.round(cam.getCy() - oyv[k] * s);
        }
        int minX = sx[0], maxX = sx[0], minY = sy[0], maxY = sy[0];
        for (int k = 1; k < m; k++) {
            minX = Math.min(minX, sx[k]); maxX = Math.max(maxX, sx[k]);
            minY = Math.min(minY, sy[k]); maxY = Math.max(maxY, sy[k]);
        }
        // cull polygons that are off-screen or smaller than a pixel
        if (maxX < -60 || minX > w + 60 || maxY < -60 || minY > h + 60) return;
        if (maxX - minX < 1 && maxY - minY < 1) return;
        g.setColor(fogged ? fog(c, dsum / 4) : c);
        // Anti-aliasing is the most expensive part of Java2D, so use it only on small /
        // medium shapes (character, coins, obstacles, distant detail). Huge flat faces
        // (ground, building walls) look fine without it and render ~4x faster.
        long area = (long) (maxX - minX) * (maxY - minY);
        boolean wantAA = highQuality || area < AA_AREA_LIMIT;
        if (wantAA != aaOn) {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                wantAA ? RenderingHints.VALUE_ANTIALIAS_ON : RenderingHints.VALUE_ANTIALIAS_OFF);
            aaOn = wantAA;
        }
        g.fillPolygon(sx, sy, m);
        // hairline of the same colour closes seams between neighbouring faces
        if (wantAA && (maxX - minX > 14 || maxY - minY > 14)) g.drawPolygon(sx, sy, m);
    }

    /** Fogged quad given as 4 world-space points (12 numbers). */
    public void quad(Color c, double... p) { fillQuad(c, true, p); }

    /** Un-fogged quad (shadows, overlays). */
    public void quadFlat(Color c, double... p) { fillQuad(c, false, p); }

    /** Lit 3D box. (cx, cz) is the centre on the ground plane, y is the bottom. */
    public void box(double cx, double y, double cz, double bw, double bh, double bd, Color base) {
        double x0 = cx - bw / 2, x1 = cx + bw / 2, y1 = y + bh, z0 = cz - bd / 2, z1 = cz + bd / 2;
        double lt = pal.light;
        if (cam.getZ() < z0)
            quad(ColorUtil.scale(base, 0.78 * lt), x0, y, z0, x1, y, z0, x1, y1, z0, x0, y1, z0);
        if (cam.getX() < x0)
            quad(ColorUtil.scale(base, 0.60 * lt), x0, y, z0, x0, y, z1, x0, y1, z1, x0, y1, z0);
        if (cam.getX() > x1)
            quad(ColorUtil.scale(base, 0.90 * lt), x1, y, z0, x1, y, z1, x1, y1, z1, x1, y1, z0);
        if (cam.getY() > y1)
            quad(ColorUtil.scale(base, 1.00 * lt), x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1);
    }

    /** Diagonal hazard stripes on a front face. segs should be odd. */
    public void stripesFront(double x0, double x1, double y0, double y1, double zf,
                             Color c, int segs, double slant) {
        double usable = (x1 - x0) - slant, sw = usable / segs;
        for (int i = 0; i < segs; i += 2) {
            double xa = x0 + i * sw;
            quad(c, xa, y0, zf, xa + sw, y0, zf, xa + sw + slant, y1, zf, xa + slant, y1, zf);
        }
    }

    public void disc(double x, double y, double z, double radius, Color c) {
        aa(true);
        if (!cam.project(x, y, z, tmp)) return;
        double d = tmp[2], rad = radius * cam.getFocal() / d;
        if (rad < 0.4) return;
        g.setColor(fog(c, d));
        g.fill(new Ellipse2D.Double(tmp[0] - rad, tmp[1] - rad, rad * 2, rad * 2));
    }

    /** Spinning coin: an ellipse squashed horizontally. */
    public void ellipse(double x, double y, double z, double radius, double squash,
                        Color outer, Color inner) {
        aa(true);
        if (!cam.project(x, y, z, tmp)) return;
        double d = tmp[2], s = cam.getFocal() / d;
        double rx = radius * s * squash, ry = radius * s, cx = tmp[0], cy = tmp[1];
        g.setColor(fog(outer, d));
        g.fill(new Ellipse2D.Double(cx - rx, cy - ry, rx * 2, ry * 2));
        g.setColor(fog(inner, d));
        g.fill(new Ellipse2D.Double(cx - rx * 0.72, cy - ry * 0.72, rx * 1.44, ry * 1.44));
    }

    /** Soft light bloom. */
    public void glow(double x, double y, double z, double radius, Color c, int alpha) {
        aa(true);
        if (!cam.project(x, y, z, tmp)) return;
        double d = tmp[2];
        if (d > 110) return;
        float rad = (float) (radius * cam.getFocal() / d);
        if (rad < 2) return;
        int a = (int) (alpha * (1 - ColorUtil.clamp((d - 30) / 80, 0, 1)));
        float cx = (float) tmp[0], cy = (float) tmp[1];
        g.setPaint(new RadialGradientPaint(new Point2D.Float(cx, cy), rad,
            new float[] { 0f, 1f },
            new Color[] { ColorUtil.alpha(c, a), ColorUtil.alpha(c, 0) }));
        g.fill(new Ellipse2D.Float(cx - rad, cy - rad, rad * 2, rad * 2));
    }

    /** Soft dark ellipse lying on the ground. */
    public void groundShadow(double x, double z, double rx, double rz, int alpha) {
        aa(true);
        if (!cam.project(x, 0.02, z, tmp)) return;
        if (!cam.project(x, 0.02, z - rz, tmp2) || !cam.project(x, 0.02, z + rz, tmp3)) return;
        double s = cam.getFocal() / tmp[2];
        double pxr = rx * s, pyr = Math.abs(tmp3[1] - tmp2[1]) / 2;
        g.setColor(new Color(0, 0, 0, (int) ColorUtil.clamp(alpha, 0, 255)));
        g.fill(new Ellipse2D.Double(tmp[0] - pxr, tmp[1] - pyr, pxr * 2, pyr * 2));
    }

    // ------------------------------------------------------------------ scenery

    public void drawBackdrop(double camX, double time) {
        aa(true);
        int hy = (int) Math.round(cam.horizonY());
        g.setPaint(new GradientPaint(0, -50, pal.skyTop, 0, hy, pal.skyBottom));
        g.fillRect(-60, -60, w + 120, hy + 62);
        g.setColor(pal.skyBottom);
        g.fillRect(-60, hy, w + 120, h - hy + 60);

        Shape old = g.getClip();
        g.clipRect(-60, -60, w + 120, hy + 62);

        if (pal.stars > 0.02) {
            for (int i = 0; i < starX.length; i++) {
                double a = pal.stars * (0.55 + 0.45 * Math.sin(time * 2 + starP[i] * 6.28));
                if (a < 0.03) continue;
                g.setColor(new Color(255, 255, 255, (int) (255 * Math.min(1, a))));
                int sz = starP[i] > 0.8 ? 3 : 2;
                g.fillRect((int) (starX[i] * w), (int) (starY[i] * hy * 0.9), sz, sz);
            }
        }

        int R = (int) (h * 0.085);
        int sunX = (int) (w * 0.62 - camX * 8), sunY = hy - (int) (R * 0.55);
        float rad = R * 3.6f;
        g.setPaint(new RadialGradientPaint(new Point2D.Float(sunX, sunY), rad,
            new float[] { 0f, 1f },
            new Color[] { ColorUtil.alpha(pal.sun, 170), ColorUtil.alpha(pal.sun, 0) }));
        g.fill(new Ellipse2D.Float(sunX - rad, sunY - rad, rad * 2, rad * 2));
        g.setColor(pal.sun);
        g.fillOval(sunX - R, sunY - R, R * 2, R * 2);
        g.setClip(old);

        skyline(0, camX, hy);
        skyline(1, camX, hy);
    }

    private void skyline(int layer, double camX, int hy) {
        int[] hs = skyline[layer];
        int bw = layer == 0 ? 56 : 80, total = bw * hs.length;
        double sc = h / 720.0 * (layer == 0 ? 1.0 : 1.35);
        Color c = layer == 0
            ? ColorUtil.scale(ColorUtil.mix(pal.skyBottom, pal.skyTop, 0.35), 0.82)
            : ColorUtil.scale(ColorUtil.mix(pal.skyBottom, pal.skyTop, 0.60), 0.52);
        int off = (int) (((camX * (layer == 0 ? 9 : 18)) % total + total) % total);
        for (int x0 = -off; x0 < w + 60; x0 += total) {
            for (int i = 0; i < hs.length; i++) {
                int bx = x0 + i * bw;
                if (bx > w + 10 || bx + bw < -10) continue;
                int bh = (int) (hs[i] * sc);
                g.setColor(c);
                g.fillRect(bx, hy - bh, bw + 1, bh + 2);
                if (layer == 1 && pal.stars > 0.15 && bh > 24) {
                    g.setColor(new Color(255, 220, 140, (int) (170 * pal.stars)));
                    for (int j = 0; j < 5; j++) {
                        int hh = (i * 73 + j * 37) % 100;
                        g.fillRect(bx + 6 + hh % (bw - 14), hy - bh + 8 + j * (bh / 6), 3, 3);
                    }
                }
            }
        }
    }

    /** Scrolling ground, curbs, sleepers and rails. */
    public void drawGround(double distance) {
        final double L = 4.0;
        final int N = 42;
        double off = distance % L, th = Config.TRACK_HALF;
        long base = (long) Math.floor(distance / L);
        Color rail = lit(new Color(176, 178, 192)), tie = lit(new Color(86, 66, 52));
        Color curbA = new Color(232, 232, 236), curbB = new Color(214, 52, 60);

        for (int k = N - 1; k >= 0; k--) {
            double z0 = -12 + k * L - off, z1 = z0 + L + 0.1;
            boolean alt = ((base + k) & 1L) == 0;
            quad(alt ? pal.ground : ColorUtil.scale(pal.ground, 0.92),
                 -90, 0, z0, 90, 0, z0, 90, 0, z1, -90, 0, z1);
            quad(alt ? pal.track : pal.trackAlt,
                 -th, 0.01, z0, th, 0.01, z0, th, 0.01, z1, -th, 0.01, z1);

            double zc = z0 + L / 2;
            Color curb = alt ? curbA : curbB;
            box(-th - 0.25, 0, zc, 0.5, 0.32, L, curb);
            box(th + 0.25, 0, zc, 0.5, 0.32, L, curb);

            for (int lane = -1; lane <= 1; lane++) {
                double lx = lane * Config.LANE_W;
                for (int j = 0; j < 4; j++) {
                    double zt = z0 + j + 0.35;
                    quad(tie, lx - 0.95, 0.02, zt, lx + 0.95, 0.02, zt,
                              lx + 0.95, 0.02, zt + 0.3, lx - 0.95, 0.02, zt + 0.3);
                }
                quad(rail, lx - 0.62, 0.04, z0, lx - 0.50, 0.04, z0, lx - 0.50, 0.04, z1, lx - 0.62, 0.04, z1);
                quad(rail, lx + 0.50, 0.04, z0, lx + 0.62, 0.04, z0, lx + 0.62, 0.04, z1, lx + 0.50, 0.04, z1);
            }
        }
    }
}
