import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Owns every GameObject, spawns content, runs collisions and keeps score. */
public class World {
    private final Random rnd = new Random();
    private final Player player = new Player();
    private final List<GameObject> objects = new ArrayList<>();
    private final List<GameObject> incoming = new ArrayList<>();
    private final double[] nextBuilding = new double[2];

    private double speed, distance, nextRowDist, dustTimer, shake, crashTime;
    private int coins;
    private boolean crashed, demo = true;

    public World() { reset(true); }

    public void reset(boolean demoMode) {
        objects.clear(); incoming.clear();
        demo = demoMode;
        distance = 0; coins = 0; crashed = false; shake = 0; crashTime = 0;
        speed = demoMode ? 16 : Config.START_SPEED;
        nextRowDist = 70;
        player.reset();
        for (int idx = 0; idx < 2; idx++) {
            int side = idx == 0 ? -1 : 1;
            double cursor = -10;
            while (cursor < Config.SPAWN_Z) {
                Building b = makeBuilding(side, cursor);
                objects.add(b);
                cursor += b.getDepth() + 0.6 + rnd.nextDouble() * 2;
            }
            nextBuilding[idx] = cursor - Config.SPAWN_Z;
        }
    }

    // ------------------------------------------------------------------ update

    public void update(double dt) {
        double target = demo ? 16
            : Config.START_SPEED + (Config.MAX_SPEED - Config.START_SPEED) * (1 - Math.exp(-distance / 3500.0));
        if (crashed) { speed = Math.max(0, speed - 60 * dt); crashTime += dt; }
        else speed += (target - speed) * Math.min(1, dt * 2);

        distance += speed * dt;
        player.update(dt, speed);

        spawnScenery();
        if (!demo && !crashed && distance >= nextRowDist) spawnRow();

        for (GameObject o : objects) o.update(dt, speed);

        if (!crashed) {
            dustTimer -= dt;
            if (player.onGround() && dustTimer <= 0) {
                dustTimer = 0.04;
                incoming.add(new Particle(player.getX() + (rnd.nextDouble() - 0.5) * 0.5, 0.1, -0.3,
                    (rnd.nextDouble() - 0.5) * 1.5, 1 + rnd.nextDouble() * 1.5, -2,
                    0.5, 0.12, 4, new Color(200, 200, 210, 200)));
            }
        }

        if (!demo && !crashed) {
            AABB pb = player.bounds();
            for (GameObject o : objects) {
                if (o instanceof Collidable) {
                    Collidable c = (Collidable) o;
                    if (c.bounds().intersects(pb)) c.onCollide(this);
                    if (crashed) break;
                }
            }
        }

        objects.addAll(incoming);
        incoming.clear();
        objects.removeIf(o -> !o.isAlive());
        shake = Math.max(0, shake - dt * 2.2);
    }

    private void spawnScenery() {
        for (int idx = 0; idx < 2; idx++) {
            if (distance >= nextBuilding[idx]) {
                double over = distance - nextBuilding[idx];
                Building b = makeBuilding(idx == 0 ? -1 : 1, Config.SPAWN_Z - over);
                incoming.add(b);
                nextBuilding[idx] = distance + b.getDepth() + 0.6 + rnd.nextDouble() * 2;
            }
        }
    }

    private Building makeBuilding(int side, double nearZ) {
        double bw = 4 + rnd.nextDouble() * 5, bd = 6 + rnd.nextDouble() * 6, bh = 8 + rnd.nextDouble() * 30;
        double cx = side * (Config.TRACK_HALF + 3.0 + bw / 2 + rnd.nextDouble() * 1.5);
        return new Building(cx, nearZ + bd / 2, bw, bh, bd, side, rnd.nextInt());
    }

    // ------------------------------------------------------------------ spawning rows

    private Obstacle randomObstacle(int lane, double z) {
        int r = rnd.nextInt(10);
        if (r < 4) return new Barrier(lane, z);
        if (r < 7) return new OverheadBar(lane, z);
        return new Train(lane, z, 14 + 4 * rnd.nextInt(3), rnd.nextInt(4));
    }

    private void coinLine(int lane, double z, int count, double spacing, double arc) {
        for (int i = 0; i < count; i++) {
            double yy = 1.1 + (arc > 0 ? arc * Math.sin(Math.PI * i / (count - 1)) : 0);
            incoming.add(new Coin(lane * Config.LANE_W, yy, z + i * spacing));
        }
    }

    private int otherLane(int lane) {
        return ((lane + 1 + 1 + rnd.nextInt(2)) % 3) - 1;
    }

    private void spawnRow() {
        double z = Config.SPAWN_Z - (distance - nextRowDist);
        double maxDepth = 1;
        int pick = rnd.nextInt(100);
        int free = rnd.nextInt(3) - 1;

        if (pick < 25) {                                   // one obstacle + coins elsewhere
            int lane = rnd.nextInt(3) - 1;
            Obstacle o = randomObstacle(lane, z);
            incoming.add(o);
            maxDepth = o.getDepth();
            coinLine(otherLane(lane), z, 6, 2.0, 0);
        } else if (pick < 50) {                            // two obstacles, one free lane
            for (int lane = -1; lane <= 1; lane++) {
                if (lane == free) continue;
                Obstacle o = randomObstacle(lane, z);
                incoming.add(o);
                maxDepth = Math.max(maxDepth, o.getDepth());
            }
            coinLine(free, z, 7, 2.0, 0);
        } else if (pick < 62) {                            // full wall: jump or slide
            boolean jump = rnd.nextBoolean();
            for (int lane = -1; lane <= 1; lane++)
                incoming.add(jump ? new Barrier(lane, z) : new OverheadBar(lane, z));
            maxDepth = 1;
        } else if (pick < 80) {                            // trains
            int len = 14 + 4 * rnd.nextInt(3);
            if (rnd.nextBoolean()) {
                for (int lane = -1; lane <= 1; lane++)
                    if (lane != free) incoming.add(new Train(lane, z, len, rnd.nextInt(4)));
                coinLine(free, z, Math.max(4, len / 2), 2.0, 0);
            } else {
                int lane = rnd.nextInt(3) - 1;
                incoming.add(new Train(lane, z, len, rnd.nextInt(4)));
                coinLine(otherLane(lane), z, Math.max(4, len / 2), 2.0, 0);
            }
            maxDepth = len;
        } else {                                           // coin arc over a barrier
            int lane = rnd.nextInt(3) - 1;
            incoming.add(new Barrier(lane, z + 5.6));
            coinLine(lane, z, 9, 1.5, 1.6);
            maxDepth = 13;
        }
        nextRowDist = distance + maxDepth + 20 + speed * 0.6 + rnd.nextDouble() * 12;
    }

    // ------------------------------------------------------------------ events

    public void collectCoin(Coin c) {
        if (!c.isAlive()) return;
        c.kill();
        coins++;
        for (int i = 0; i < 8; i++) {
            incoming.add(new Particle(c.getX(), c.getY(), c.getZ(),
                (rnd.nextDouble() - 0.5) * 4, rnd.nextDouble() * 4, (rnd.nextDouble() - 0.5) * 4,
                0.5, 0.1, 8, new Color(255, 220, 90)));
        }
    }

    public void crash() {
        if (crashed || demo) return;
        crashed = true; crashTime = 0; shake = 1;
        player.setVisible(false);
        Color[] cols = { new Color(232, 64, 86), new Color(38, 58, 128), new Color(242, 190, 150),
                         new Color(28, 200, 200), new Color(255, 190, 20), Color.WHITE };
        for (int i = 0; i < 70; i++) {
            incoming.add(new Particle(player.getX(), 0.3 + rnd.nextDouble() * 1.6, 0,
                (rnd.nextDouble() - 0.5) * 9, rnd.nextDouble() * 8, (rnd.nextDouble() - 0.2) * 9,
                0.9 + rnd.nextDouble() * 0.8, 0.12 + rnd.nextDouble() * 0.14, 22,
                cols[rnd.nextInt(cols.length)]));
        }
    }

    // ------------------------------------------------------------------ getters

    public void collectRenderables(List<GameObject> out) { out.addAll(objects); out.add(player); }
    public Player getPlayer() { return player; }
    public Palette getPalette() { return Palette.forDistance(distance); }
    public boolean isCrashed() { return crashed; }
    public double getCrashTime() { return crashTime; }
    public double getShake() { return shake; }
    public double getDistance() { return distance; }
    public double getSpeed() { return speed; }
    public int getCoins() { return coins; }
    public int getScore() { return (int) distance + coins * 10; }
}
