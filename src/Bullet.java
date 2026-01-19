import java.awt.*;

public class Bullet {

    double x, y;
    double dx, dy;
    int size = 6;
    double speed = 8;

    public Bullet(int startX, int startY, int targetX, int targetY) {
        x = startX;
        y = startY;

        double angle = Math.atan2(targetY - startY, targetX - startX);
        dx = Math.cos(angle) * speed;
        dy = Math.sin(angle) * speed;
    }

    public void update() {
        x += dx;
        y += dy;
    }

    public boolean isOffScreen() {
        return x < -10 || x > 900 || y < -10 || y > 700;
    }

    public Rectangle getBounds() {
        return new Rectangle((int)x, (int)y, size, size);
    }

    public void draw(Graphics g) {
        g.setColor(Color.YELLOW);
        g.fillOval((int)x, (int)y, size, size);
    }
}
