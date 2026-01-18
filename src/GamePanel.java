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

    // ===== ИГРОВОЙ ПОТОК =====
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

    // ===== КОНСТРУКТОР =====
    public GamePanel() {
        this.setPreferredSize(new Dimension(800, 600));
        this.setFocusable(true);
        this.setBackground(Color.BLACK);
        this.addKeyListener(this);

        player = new Player(380, 500);

        // Загрузка фона
        try {
            background = ImageIO.read(
                    Objects.requireNonNull(getClass().getResource("/resources/background.png"))
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== ЗАПУСК ИГРЫ =====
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

    // ===== ОСНОВНАЯ ЛОГИКА =====
    private void update() {
        // --- Игрок ---
        player.update(up, down, left, right, getWidth(), getHeight());

        // --- Спавн врагов ---
        spawnTimer++;

        if (spawnTimer > 60) { // раз в секунду
            spawnEnemy();
            spawnTimer = 0;
        }

        // --- Обновление врагов ---
        Iterator<Enemy> enemyIterator = enemies.iterator();

        while (enemyIterator.hasNext()) {
            Enemy enemy = enemyIterator.next();
            enemy.update(player);

            // Столкновение с игроком
            if (player.getBounds().intersects(enemy.getBounds())) {
                running = false;
                JOptionPane.showMessageDialog(this, "Game Over!");

                return;
            }
        }

        // --- Обновление пуль ---
        Iterator<Bullet> bulletIterator = bullets.iterator();

        while (bulletIterator.hasNext()) {
            Bullet bullet = bulletIterator.next();
            bullet.update();

            if (bullet.isOffScreen()) {
                bulletIterator.remove();

                continue;
            }

            // Проверка попаданий
            Iterator<Enemy> eIt = enemies.iterator();

            while (eIt.hasNext()) {
                Enemy enemy = eIt.next();
                if (bullet.getBounds().intersects(enemy.getBounds())) {
                    eIt.remove();
                    bulletIterator.remove();
                    score++; // +10 очков за врага

                    break;
                }
            }
        }
    }

    // ===== СПАВН ВРАГОВ =====
    private void spawnEnemy() {
        int x = random.nextInt(getWidth() - 30);
        int y = -30; // сверху экрана

        enemies.add(new Enemy(x, y));
    }

    // ===== ОТРИСОВКА =====
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Фон
        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), null);
        }

        // Игрок
        player.draw(g);

        // Враги
        for (Enemy enemy : enemies) {
            enemy.draw(g);
        }

        // Пули
        for (Bullet bullet : bullets) {
            bullet.draw(g);
        }

        // Очки
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + score, 10, 25);
    }

    // ===== ОЧКИ =====
    private int score = 0;

    // ===== КЛАВИАТУРА =====
    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W -> up = true;
            case KeyEvent.VK_S -> down = true;
            case KeyEvent.VK_A -> left = true;
            case KeyEvent.VK_D -> right = true;
            case KeyEvent.VK_SPACE -> {
                bullets.add(new Bullet(
                        player.x + player.size / 2,
                        player.y
                ));
            }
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
    public void keyTyped(KeyEvent e) {
        // не используется
    }
}
