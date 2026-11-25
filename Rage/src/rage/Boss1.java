package rage;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class Boss1 {
	int health;
	int sizeX;
	int sizeY;
	int speed;
	boolean isAlive;
	boolean isTargetable;
	int x;
	int y;
	int resetX;
	int resetY;
	boolean dangerous;
	BossState currentState;
	int explosionTime = 120;
	boolean isExploding = false;
	int waitTime = 60;
	boolean isDoingStuff = false;
	int arenaWidth;
	boolean laserAcive = false;
	boolean aura = false;
	int dirX = 0;
	int dirY = 0;
	boolean chaosStarted = false;

	int maxHealt;
	int healthBarWidth = 2;
	int healthBarHeight = 10;
	BufferedImage bossImage;
	

	enum BossState {
		Idle,
		Attacking,
		Zooming,
		Charging,
		Chaos,
		Exploding
	}

	public Boss1(int health, int sizeX, int sizeY, int speed, int x, int y,int arenaWidth) {
		this.health = health;
		this.sizeX = sizeX;
		this.sizeY = sizeY;
		this.speed = speed;
		this.x = x;
		this.y = y;
		this.resetX = x;
		this.resetY = y;
		this.isAlive = true;
		this.isTargetable = true;
		this.currentState = BossState.Idle;
		this.dangerous = false;
		this.maxHealt = health;
		this.arenaWidth = arenaWidth;
		bossImage = ResourceLoader.loadImage("/boss.png");
		
	}

	public void draw(Graphics2D g2) {
		if (aura) {
			g2.setColor(new Color(255, 0, 0, 100));
			g2.fillOval(x - 20, y - 20, sizeX + 40, sizeY + 40);
		}
	
		if (bossImage != null) {
		g2.drawImage(bossImage, x, y, sizeX, sizeY, null);
		}else {
			g2.setColor(Color.RED);
			g2.fillRect(x, y, sizeX, sizeY);
		}
		int centerX = x + sizeX / 2;
		int startHealthBar = centerX - ((maxHealt / 2) * healthBarWidth);
		for (int i = 0; i <= maxHealt - 1; i++) {
			if (i <= health) {
				g2.setColor(Color.red);
			} else {
				g2.setColor(Color.cyan);
			}
			g2.fillRect(startHealthBar + (i * healthBarWidth), y - 30, healthBarWidth, healthBarHeight);
		}
	}

	public Rectangle getBounds() {
		return new Rectangle(x, y, sizeX, sizeY);
	}

	private void resetPosition() {
		this.x = resetX;
		this.y = resetY;
	}

	public void takeDamage(int damage) {
		if (isTargetable) {
			health -= damage;
			if (health <= 0) {
				isAlive = false;
				currentState = BossState.Exploding;
			}
		}
	}

	public void update() {
		if (!isDoingStuff && currentState != BossState.Exploding && currentState != BossState.Chaos && currentState != BossState.Charging) {
			nextMove();
			isDoingStuff = true;
		}

		switch (currentState) {
		case Idle:
			waitTime--;
			if (waitTime <= 0) {
				isDoingStuff = false;
			}
			System.out.println("State: " + currentState);
			break;

		case Attacking:
			waitTime--;
			if (waitTime <= 0) {
				isDoingStuff = false;
			}
			if (!laserAcive) {
				GamePanel.boss1Lasers.add(new Boss1_Laser(x + sizeX / 2, y + sizeY / 2, 30, 30, this));
				laserAcive = true;
				
			}
			break;

		case Zooming:
			System.out.println("State: " + currentState);
			waitTime--;

			if (waitTime > 0) {
				x += dirX * speed;
				y += dirY * speed;

				
				if (x < 0) {
					x = 0;
					dirX *= -1;
				} else if (x > arenaWidth - sizeX) {
					x = arenaWidth - sizeX;
					dirX *= -1;
				}

				if (y < 0) {
					y = 0;
					dirY *= -1;
				} else if (y > GamePanel.screenHeight - sizeY) {
					y = GamePanel.screenHeight - sizeY;
					dirY *= -1;
				}
			}

			if (waitTime <= 0) {
				isDoingStuff = false;
			}
			break;

		case Charging:
			waitTime--;
			aura = true;
			if (waitTime <= 0) {
				isDoingStuff = false;
				currentState = BossState.Chaos;
				aura = false;
				waitTime = 180;
			}
			
			
			break;

		case Chaos:
			waitTime--;
			System.out.println("State: " + currentState);
			if (waitTime % 10 == 0) {
				int ran = (int) (Math.random() * 2);
				if (ran == 0) {
					GamePanel.boss1Chaos.add(new Boss_chaos(this));
				}
			
			}
			
			if (waitTime <= 0) {
				isDoingStuff = false;
				nextMove();
			}
			break;

		case Exploding:
			resetPosition();
			explosionTime--;
			System.out.println("Explosion time: " + explosionTime);
			if (!isExploding) {
				isExploding = true;
				for (int i = 0; i < 5; i++) {
					int offsetX = (int) (Math.random() * sizeX) - sizeX / 2;
					int offsetY = (int) (Math.random() * sizeY) - sizeY / 2;
					GamePanel.explosions.add(new Explosion(x + sizeX / 2 + offsetX, y + sizeY / 2 + offsetY, sizeX, sizeY, 120, 10));
				}
			}
			if (explosionTime <= 0) {
				isAlive = false;
				GamePanel.bosses.remove(this);
			}
			break;

		default:
			currentState = BossState.Idle;
			break;
		}
	}

	private void nextMove() {
		laserAcive = false;
		int choice = (int) (Math.random() * 4);
		System.out.println("Next Move: " + choice);

		if (choice == 0) {
			waitTime = 60;
			dirX = (Math.random() < 0.5) ? -1 : 1;
			dirY = (Math.random() < 0.5) ? -1 : 1;
			currentState = BossState.Zooming;
		} else if(choice == 1){
			waitTime = 30;
			currentState = BossState.Idle;
		}else if(choice == 2){
			waitTime = 60;
			currentState = BossState.Attacking;
		}else if(choice == 3){
			waitTime = 60;
			currentState = BossState.Charging;
		}
	}
}