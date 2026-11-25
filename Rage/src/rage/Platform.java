package rage;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class Platform {
	BufferedImage platformImage = ResourceLoader.loadImage("/PF_Texture.png");
    public int x, y, width, height,speed;
    public int velocityX,velocityY;

    public Platform(int x, int y, int width, int height, int speed) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public void draw(Graphics2D g2) {
        int parts = width / 16;
        for (int i = 0; i < parts; i++) {
			g2.drawImage(platformImage, x + i * 16, y, 16, height, null);
		}
    }
}