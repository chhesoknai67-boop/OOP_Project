import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Swing panel: game loop, keyboard input, scene rendering order and state machine. */
public class GamePanel extends JPanel {
    private final World world = new World();
    private final Camera camera = new Camera();
    private final Renderer renderer = new Renderer(camera);
    private final Hud hud = new Hud();
    private final List<GameObject> drawList = new ArrayList<>();
    private final Set<Integer> down = new HashSet<>();
    private final Random rnd = new Random();

    private GameState state = GameState.MENU;
    private int best;
    private double time;
    private long last = System.nanoTime();

    public GamePanel() {
        setPreferredSize(new Dimension(1280, 720));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (down.add(e.getKeyCode())) onKey(e.getKeyCode());
            }
            @Override public void keyReleased(KeyEvent e) { down.remove(e.getKeyCode()); }
        });
        new Timer(16, e -> tick()).start();
    }

    private void startGame() {
        world.reset(false);
        state = GameState.PLAYING;
    }

    private void onKey(int k) {
        Player p = world.getPlayer();
        switch (state) {
            case MENU:
                if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) startGame();
                break;
            case GAME_OVER:
                if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) startGame();
                break;
            case PAUSED:
                if (k == KeyEvent.VK_P || k == KeyEvent.VK_ESCAPE || k == KeyEvent.VK_ENTER)
                    state = GameState.PLAYING;
                break;
            case PLAYING:
                switch (k) {
                    case KeyEvent.VK_LEFT:  case KeyEvent.VK_A: p.moveLeft(); break;
                    case KeyEvent.VK_RIGHT: case KeyEvent.VK_D: p.moveRight(); break;
                    case KeyEvent.VK_UP: case KeyEvent.VK_W: case KeyEvent.VK_SPACE: p.jump(); break;
                    case KeyEvent.VK_DOWN: case KeyEvent.VK_S: p.slide(); break;
                    case KeyEvent.VK_P: case KeyEvent.VK_ESCAPE: state = GameState.PAUSED; break;
                    default: break;
                }
                break;
        }
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = Math.min(0.05, (now - last) / 1e9);
        last = now;
        time += dt;
        if (state != GameState.PAUSED) {
            world.update(dt);
            camera.follow(world.getPlayer().getX(), dt);
        }
        if (state == GameState.PLAYING && world.isCrashed()) {
            best = Math.max(best, world.getScore());
            if (world.getCrashTime() > 1.1) state = GameState.GAME_OVER;
        }
        repaint();
    }

    private void hints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    @Override protected void paintComponent(Graphics gr) {
        super.paintComponent(gr);
        int w = getWidth(), h = getHeight();

        Graphics2D g = (Graphics2D) gr.create();
        hints(g);
        renderer.begin(g, world.getPalette(), w, h);
        double sh = world.getShake();
        if (sh > 0) g.translate((rnd.nextDouble() - 0.5) * 26 * sh, (rnd.nextDouble() - 0.5) * 26 * sh);

        renderer.drawBackdrop(camera.getX(), time);
        renderer.drawGround(world.getDistance());

        drawList.clear();
        world.collectRenderables(drawList);
        drawList.sort(Comparator.comparingDouble(GameObject::sortZ).reversed());
        for (GameObject o : drawList) {
            renderer.setHighQuality(o.highQuality());
            o.render(renderer);
        }
        renderer.setHighQuality(false);
        g.dispose();

        Graphics2D hg = (Graphics2D) gr.create();
        hints(hg);
        hud.drawEffects(hg, w, h, world.getSpeed(), time);
        switch (state) {
            case MENU:      hud.drawMenu(hg, w, h, time, best); break;
            case PLAYING:   hud.drawPlaying(hg, w, h, world, best); break;
            case PAUSED:    hud.drawPlaying(hg, w, h, world, best); hud.drawPaused(hg, w, h); break;
            case GAME_OVER: hud.drawGameOver(hg, w, h, world, best, time); break;
        }
        hg.dispose();
        Toolkit.getDefaultToolkit().sync();
    }
}
