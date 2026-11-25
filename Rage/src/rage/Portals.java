package rage;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class Portals {
	int x;
	int y;
	int sizeX;
	int sizeY;
	Portals nextPortal;
	int radians = 0;
	BufferedImage portalImageRed;
	BufferedImage portalImageBlue;
	
	
	public Portals(int x, int y, Portals nextPortal) {
		this.x = x;
		this.y = y;
		this.nextPortal = nextPortal;
		this.sizeX = 40;
		this.sizeY = 65;
		portalImageRed = ResourceLoader.loadImage("/port_red.png");
		portalImageBlue = ResourceLoader.loadImage("/port_blue.png");
	}
	
	public void draw(Graphics2D g) {
		AffineTransform oldTransform = g.getTransform();
		int cx = x + sizeX / 2;
		int cy = y + sizeY / 2;
		g.rotate(Math.toRadians(radians*-1),cx,cy);
		g.setColor(Color.MAGENTA);
		if (portalImageRed != null) {
			g.drawImage(portalImageRed, x, y, sizeX, sizeY, null);
		} else {
			g.fillOval(x, y, sizeX, sizeY);
		}
		
		g.setTransform(oldTransform);
		g.rotate(Math.toRadians(radians),cx,cy);
		g.setColor(Color.CYAN);		
		if (portalImageBlue != null) {
			g.drawImage(portalImageBlue, x, y, sizeX, sizeY, null);
		} else {
			g.fillOval(x, y, sizeX, sizeY);
		}
		g.setTransform(oldTransform);
	}
	
	public void update() {
		radians += 3;
		if (radians >= 360) {
			radians = 0;
		}
	}
	public Rectangle getBounds() {
		return new Rectangle(x, y, sizeX, sizeY);
	}
	
	public void tp() {
		if (nextPortal != null) {
			GamePanel.playerX = nextPortal.x;
			GamePanel.playerY = nextPortal.y - nextPortal.sizeY -10;
		}
	}
}
