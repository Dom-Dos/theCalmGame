package rage;

import java.awt.Color;
import java.awt.Rectangle;

public class Boss_chaos {
	
	int sizeX,sizeY;
	int x,y;
	boolean created = false;
	Boss1 boss;
	int timer = 180;
	Color color = new Color(255, 0, 0, 100);
	public Boss_chaos(Boss1 boss) {
		y = 0;
		this.boss =  boss;
		x = (int) (Math.random() * (GamePanel.screenWidth * 1.5));
		sizeX = 50;
		sizeY = 100;
	}
	
	public void update() {
		if (boss.currentState != Boss1.BossState.Chaos || boss.currentState == Boss1.BossState.Charging) {
			GamePanel.boss1Chaos.remove(this);
		}
		timer--;
		if (sizeX < 150) {
			sizeX += 3;
		}if (sizeY < 1000) {
			sizeY += 50;
		}
		if (timer > 90) {
			color = new Color(255, 255, 255, 100);
		}else if (timer > 0) {
			color = new Color(255, 0, 0, 200);
		}
	}
	
	public void draw(java.awt.Graphics2D g2) {
		g2.setColor(color);
		g2.fillRect(x, y, sizeX, sizeY);
	}
	
	public Rectangle getBounds() {
		if (color.equals( new Color(255, 0, 0, 200))){
		return new Rectangle(x, y, sizeX, sizeY);
	}
		return new Rectangle(0,0,0,0);
	}
	
}

