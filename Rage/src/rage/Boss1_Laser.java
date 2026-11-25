package rage;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

import rage.Boss1.BossState;

public class Boss1_Laser {
	int x;
	int y;
	int sizeX;
	int sizeY;
	int speed;
	int dirX;
	int dirY;
	Boss1 boss;
	int radians = 0;
	BufferedImage laserImage;
	
	
	public Boss1_Laser(int x, int y, int sizeX, int sizeY,Boss1 boss) {
		this.x = x;
		this.y = y;
		this.sizeX = sizeX;
		this.sizeY = sizeY;
		this.boss = boss;
		laserImage = ResourceLoader.loadImage("/laser_up.png");
	}
	
	public void draw(Graphics2D g) {
		AffineTransform oldTransform = g.getTransform();
		g.setColor(Color.BLUE);
		g.rotate(Math.toRadians(radians), boss.x + boss.sizeX / 2, boss.y + boss.sizeY / 2);
		//g.fillRect(boss.x + boss.sizeX / 2, boss.y + boss.sizeY / 2, sizeX, sizeY);
		g.drawImage(laserImage, boss.x + boss.sizeX / 2, boss.y + boss.sizeY / 2, sizeX, sizeY, null);
		g.setTransform(oldTransform);
	}
	
	public void update() {
		radians += 3;
	
		sizeY += 15;
		if (sizeX > 200) {
			sizeX = 200;
		}
		if (sizeY > 200) {
			sizeY = 200;
		}
		if (boss.currentState != BossState.Attacking) {
			GamePanel.boss1Lasers.remove(this);
		}
		

	}

	public Shape getBounds() {
	    int cx = boss.x + boss.sizeX / 2;
	    int cy = boss.y + boss.sizeY / 2;

	    Rectangle baseRect = new Rectangle(cx, cy, sizeX, sizeY);

	    AffineTransform transform = new AffineTransform();
	    transform.rotate(Math.toRadians(radians), cx, cy);

	    return transform.createTransformedShape(baseRect);
	}
}
