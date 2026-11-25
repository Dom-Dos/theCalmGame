package rage;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Final {
	int x,y,sizeX,sizeY;
	
	
	public static void start(int health) {
        for (int i = 0; i < health; i++) {
            GamePanel.finals.add(new Final(i * 60, 0, 40, 40));
        }
    }
	public Final(int x, int y, int sizeX, int sizeY) {
		this.x = x;
		this.y = y;
		this.sizeX = sizeX;
		this.sizeY = sizeY;
		
	}
	public void draw(Graphics2D g2) {
		g2.setColor(Color.red);
		g2.fillOval(x, y, sizeX, sizeY);
	}
	public void update() {
		int cX = GamePanel.getPlayerX()+GamePanel.playerSize/2;
		int cY = GamePanel.getPlayerY()+GamePanel.playerSize/2;
		
		if(cX < x) {
			x-=1;
	}	else if(cX > x) {
			x+=1;
		}
		if(cY < y) {
			y-=1;
		}else if(cY > y) {
			y+=1;
		}
		
		
	}
	public Rectangle getBounds() {
		return new Rectangle(x, y, sizeX, sizeY);
	}
	
}


