import javax.swing.JPanel;
import javax.swing.JOptionPane;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Objects;
import java.util.Random;

public class GamePanel extends JPanel implements Runnable, KeyListener {

    // ===== ПОТОК =====
    private Thread gameThread;
    private boolean running = false;

    // ===== ИГРОВЫЕ ОБЪЕКТЫ =====
    private Player player;
    private ArrayList<Enemy> enemies = new ArrayList<>();
    private ArrayList<Bullet> bullets = new ArrayList<>();

    // ===== ФОН =====
    private BufferedImage background;

    // ===== УПРАВЛЕНИЕ =====
    private boolean up, down, left, right;

    // ===== СПАВН ВРАГОВ =====
    private Random random = new Random();
    private int spawnTimer = 0;

    // ===== АВТОСТРЕЛЬБА =====
    private int shootTimer = 0;
    private final int SHOOT_DELAY = 65; // ~1 выстрел/сек

    // ===== ОЧКИ =====
    private int score = 0;

    // ===== КОНСТРУКТОР =====
    public GamePanel() {
        setPreferredSize(new Dimension(800, 600));
        setFocusable(true);
        setBackground(Color.BLACK);
        addKeyListener(this);

        player = new Player(380, 280);

        try {
            background = ImageIO.read(
                    Objects.requireNonNull(getClass().getResource("/resources/background.png"))
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== ЗАПУСК =====
    public void startGame() {
        running = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    // ===== ИГРОВОЙ ЦИКЛ =====
    @Override
    public void run() {
        while (running) {
            update();
            repaint();

            try {
                Thread.sleep(16); // ~60 FPS
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    // ===== ЛОГИКА =====
    private void update() {

        // --- Игрок ---
        player.update(up, down, left, right, getWidth(), getHeight());

        // --- Спавн врагов ---
        spawnTimer++;

        if (spawnTimer >= 60) {
            spawnEnemy();
            spawnTimer = 0;
        }

        // --- Обновление врагов ---
        Iterator<Enemy> enemyIterator = enemies.iterator();
        while (enemyIterator.hasNext()) {
            Enemy enemy = enemyIterator.next();
            enemy.update(player);

            if (player.getBounds().intersects(enemy.getBounds())) {
                running = false;
                JOptionPane.showMessageDialog(this,
                        "Game Over\nScore: " + score);

                return;
            }
        }

        // --- Автострельба ---
        shootTimer++;

        if (shootTimer >= SHOOT_DELAY) {
            shootAtNearestEnemy();
            shootTimer = 0;
        }

        // --- Пули ---
        Iterator<Bullet> bulletIterator = bullets.iterator();
        while (bulletIterator.hasNext()) {
            Bullet bullet = bulletIterator.next();
            bullet.update();

            if (bullet.isOffScreen()) {
                bulletIterator.remove();

                continue;
            }

            Iterator<Enemy> eIt = enemies.iterator();

            while (eIt.hasNext()) {
                Enemy enemy = eIt.next();

                if (bullet.getBounds().intersects(enemy.getBounds())) {
                    eIt.remove();
                    bulletIterator.remove();
                    score++;

                    break;
                }
            }
        }
    }

    // ===== СПАВН ВРАГА С ЛЮБОЙ СТОРОНЫ =====
    private void spawnEnemy() {
        int side = random.nextInt(4);
        int x = 0, y = 0;

        switch (side) {
            case 0 -> { // сверху
                x = random.nextInt(getWidth() - 30);
                y = -30;
            }
            case 1 -> { // снизу
                x = random.nextInt(getWidth() - 30);
                y = getHeight() + 30;
            }
            case 2 -> { // слева
                x = -30;
                y = random.nextInt(getHeight() - 30);
            }
            case 3 -> { // справа
                x = getWidth() + 30;
                y = random.nextInt(getHeight() - 30);
            }
        }

        enemies.add(new Enemy(x, y));
    }

    // ===== БЛИЖАЙШИЙ ВРАГ =====
    private Enemy getNearestEnemy() {
        Enemy nearest = null;
        double minDist = Double.MAX_VALUE;

        for (Enemy enemy : enemies) {
            double dx = enemy.x - player.x;
            double dy = enemy.y - player.y;
            double dist = Math.sqrt(dx * dx + dy * dy);

            if (dist < minDist) {
                minDist = dist;
                nearest = enemy;
            }
        }

        return nearest;
    }

    // ===== СТРЕЛЬБА =====
    private void shootAtNearestEnemy() {
        if (enemies.isEmpty()) {
            return;
        }

        Enemy target = getNearestEnemy();
        if (target == null) {
            return;
        }

        bullets.add(new Bullet(
                player.x + 20,
                player.y + 20,
                target.x + 15,
                target.y + 15
        ));
    }

    // ===== ОТРИСОВКА =====
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (background != null) {
            g.drawImage(background, 0, 0,
                    getWidth(), getHeight(), null);
        }

        player.draw(g);

        for (Enemy enemy : enemies) {
            enemy.draw(g);
        }

        for (Bullet bullet : bullets) {
            bullet.draw(g);
        }

        // Очки
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + score, 10, 25);
    }

    // ===== КЛАВИАТУРА =====
    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W -> up = true;
            case KeyEvent.VK_S -> down = true;
            case KeyEvent.VK_A -> left = true;
            case KeyEvent.VK_D -> right = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W -> up = false;
            case KeyEvent.VK_S -> down = false;
            case KeyEvent.VK_A -> left = false;
            case KeyEvent.VK_D -> right = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}
}
