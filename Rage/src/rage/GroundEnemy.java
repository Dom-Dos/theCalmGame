package rage;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class GroundEnemy {
    public int x;
    public int y;
    public int sizeX;
    public int sizeY;
    public int speed;
    public boolean movingRight = true;
    public int originalSpeed;
    public int negativSpeed;
    public BufferedImage enemyImage = ResourceLoader.loadImage("/sonic.png");
    public int angle = 0;

    private Platform assignedPlatform = null;

    public GroundEnemy(int x, int y, int speed) {
        this.x = x;
        this.y = y;
        this.speed = Math.abs(speed);
        this.originalSpeed = Math.abs(speed);
        this.negativSpeed = Math.abs(speed) * -1;
        this.sizeX = 40;
        this.sizeY = 40;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, sizeX, sizeY);
    }

    public void draw(Graphics2D g2) {
        AffineTransform oldTransform = g2.getTransform();
        g2.rotate(Math.toRadians(angle), x + sizeX / 2.0, y + sizeY / 2.0);
        if (enemyImage != null) {
            g2.drawImage(enemyImage, x, y, sizeX, sizeY, null);
        } else {
            g2.setColor(Color.GRAY);
            g2.fillRect(x, y, sizeX, sizeY);
        }
        g2.setTransform(oldTransform);
    }

    private Platform findPlatform(ArrayList<Platform> platforms) {
        for (Platform pf : platforms) {
            if (this.getBounds().intersects(pf.getBounds())) {
                return pf;
            }
        }
        return null;
    }

    public void update(ArrayList<Platform> platforms) {
        if (angle >= 360) {
            angle = 0;
        } else {
            angle += 30;
        }

        if (assignedPlatform == null) {
            assignedPlatform = findPlatform(platforms);
            if (assignedPlatform != null) {
                this.y = assignedPlatform.y - this.sizeY;
                int minX = assignedPlatform.x;
                int maxX = assignedPlatform.x + assignedPlatform.width - this.sizeX;
                if (this.x < minX) {
                    this.x = minX;
                } else if (this.x > maxX) {
                    this.x = maxX;
                }
            }
        }

        if (assignedPlatform != null) {
            int minX = assignedPlatform.x;
            int maxX = assignedPlatform.x + assignedPlatform.width - this.sizeX;

            if (maxX <= minX) {
                this.x = minX;
                return;
            }

            if (movingRight) {
                speed = originalSpeed;
                x += speed;
                if (x >= maxX) {
                    x = maxX;
                    movingRight = false;
                }
            } else {
                speed = negativSpeed;
                x += speed;
                if (x <= minX) {
                    x = minX;
                    movingRight = true;
                }
            }
        }
    }
}