package rage;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.Area;
import java.util.ArrayList;
import java.awt.image.BufferedImage;

public class GamePanel extends JPanel implements Runnable {

	private static final long serialVersionUID = 1L;

	public int gameState;
	public final int playState = 1;
	public final int gameOverState = 2;
	public final int startState = 3;
	public final int keyBindState = 4;
	public final int levelSelectState = 5;

	public int maxHealth = 10;
	public int currentHealth = maxHealth;

	private long playTimeMs = 0;
	private long lastTimeMs = System.currentTimeMillis();

	private int currentLevel = 1;
	public int levelAvailable = 1;

	public int getCurrentLevel() {
		return currentLevel;
	}

	public long getPlayTimeMs() {
		return lastTimeMs;
	}

	// boolean für animationen
	boolean playerInAni = false;
	boolean fireballAniRight = false;
	boolean fireballAniLeft = false;
	int AniTimer = 30;

	public void saveProgress() {
		JsonSave.save(this);
	}

	
	public void applySaveData() {
		SaveData infos = JsonSave.load();
		if (infos != null) {
			this.levelAvailable = infos.levelAvailable;
			this.lastTimeMs = infos.playTimeMs;

			keyH.codeUp = infos.codeUp;
			keyH.codeDown = infos.codeDown;
			keyH.codeLeft = infos.codeLeft;
			keyH.codeRight = infos.codeRight;
			keyH.codeDash = infos.codeDash;
			keyH.codeShot = infos.codeShot;
			keyH.codeSword = infos.codeSword;
			keyH.codeInteract = infos.codeInteract;

			if (oB != null) {
				oB.refreshBindingsFromKeyHandler();
			}
		}
	}

	private Image cutsceneGif;
	private BufferedImage playerImg;
	private BufferedImage platformImg;
	private BufferedImage backgroundImg;
	private BufferedImage directionImg;
	private BufferedImage playerDashImg;

	boolean rotate = false;
	boolean fearGif = false;

	public static final int originalplayerSize = 16;
	public static final int scale = 3;
	public static final int playerSize = originalplayerSize * scale;

	public final static int maxScreenCol = 16;
	public final static int maxScreenRow = 12;
	public final static int screenWidth = playerSize * maxScreenCol;
	public final static int screenHeight = playerSize * maxScreenRow;

	private int FPS = 60;
	private Thread gameThread;

	Sound music = new Sound();
	Sound hit = new Sound();

	KeyHandler keyH = new KeyHandler();
	OptButtons oB = new OptButtons(this, keyH);
	public int highlightIndex = 1;
	public int delayMenuButtons = 0;
	public int highlightMenu = 1;
	Message msg = new Message(this);

	public int maxLife = 3;
	public int currentLife = maxLife;
	int life = 5;
	int playerDmgTimer = 0;
	static int playerX = 100;
	static int playerY = 100;
	int playerSpeed = 4;
	String lastFaced = "right";

	int cameraX = 0;
	int cameraY;
	boolean yCameraLocked = false;

	boolean jumpScare = false;
	double velocityY = 0;
	double dashVelocityX = 0;
	double gravity = 0.5;
	double dashBrake = 0.5;
	double dashStrength = 15;
	double jumpStrength = -12;
	boolean isGrounded = false;
	double dashtime = dashStrength / dashBrake;

	ArrayList<Shot> playerBullets = new ArrayList<>();
	ArrayList<Sword> playerSword = new ArrayList<>();

	ArrayList<GroundEnemy> gEnemy = new ArrayList<>();
	public static int playerFacingDirection = 1;
	int shootCooldown = 0;
	final int SHOOT_DELAY = 30;

	int fallen_multiplier = 1;

	ArrayList<Hook> grabHook = new ArrayList<>();
	public boolean hookActive;
	private Hook currentHook = null;
	private boolean isHooked = false;

	public static ArrayList<Platform> platforms = new ArrayList<>();
	private SmashingP ridingStone = null;

	ArrayList<Ball> bullets = new ArrayList<>();

	ArrayList<SpikeTraps> spikes = new ArrayList<>();

	ArrayList<AgileEnemy> aEnemys = new ArrayList<>();
	public static ArrayList<ProjectileAE> aep = new ArrayList<>();

	static ArrayList<Explosion> explosions = new ArrayList<>();
	static ArrayList<Boss1> bosses = new ArrayList<>();

	ArrayList<Lava> lava = new ArrayList<>();
	public static ArrayList<LavaFireball> lavaSparks = new ArrayList<>();

	static ArrayList<Boss1_Laser> boss1Lasers = new ArrayList<>();
	static ArrayList<Portals> portals = new ArrayList<>();
	boolean arenaSpawned = false;
	boolean waitForJumpScare = true;
	static ArrayList<Boss_chaos> boss1Chaos = new ArrayList<>();
	static ArrayList<Final> finals = new ArrayList<>();
	boolean finalProgress = false;
	boolean endStartet = false;
	public GamePanel() {
		this.setPreferredSize(new Dimension(screenWidth, screenHeight));
		this.setBackground(Color.BLACK);
		this.setDoubleBuffered(true);

		this.addKeyListener(keyH);
		this.setFocusable(true);

		this.gameState = startState;

		playerImg = ResourceLoader.loadImage("/south.png");
		platformImg = ResourceLoader.loadImage("/PF_Texture.png");
		backgroundImg = ResourceLoader.loadImage("/BGP1.jpg");
		playerDashImg = ResourceLoader.loadImage("/dash.png");
		cutsceneGif = new javax.swing.ImageIcon(getClass().getResource("/fearGif.gif")).getImage();

		playMusic("/BG_Music.wav");

		if (JsonSave.load() != null) {
			applySaveData();
		}
	}

	public void loadLevel(int level) {
		resetGame();

		yCameraLocked = false;
		arenaSpawned = false;
		playerX = 100;
		playerY = 100;
		velocityY = 0;

		if (level == 1) {

			platforms.add(new Platform(0, 500, 800, 30, 0));
			Portals portal1 = new Portals(200, 400, null);
			Portals portal2 = new Portals(400, 300, portal1);
			Portals portal3 = new Portals(600, 400, null);
			Portals portal4 = new Portals(800, 300, null);
			portal1.nextPortal = portal4;
			portal4.nextPortal = portal3;
			
			portals.add(portal1);
			portals.add(portal2);
			portals.add(portal4);
			
			platforms.add(new Platform(2000, 500, 800, 30, 0));
			
			Portals portal5 = new Portals(2200, 400, null);
			Portals portal6 = new Portals(2400, 300, null);
			Portals portal7 = new Portals(2600, 400, null);
			portal3.nextPortal = portal7;
			portal6.nextPortal = portal5;
			portals.add(portal3);
			portal7.nextPortal = portal2;
			Portals portal8 = new Portals(2800, 300, null);
			portal5.nextPortal = portal8;
			
			portals.add(portal5);
			portals.add(portal6);
			portals.add(portal7);
			
			
			platforms.add(new Platform(4000, 500, 800, 30, 0));
			Portals portal9 = new Portals(4200, 400, null);
			portal8.nextPortal = portal9;
			portals.add(portal8);
		
			//Final.start(currentHealth);

			

		} else if (level == 2) {

			platforms.add(new Platform(0, 480, 600, 30, 0));
			spikes.add(new SpikeTraps(330, 480, 75, 1));

			platforms.add(new Platform(730, 480, 500, 30, 0));
			gEnemy.add(new GroundEnemy(730, 460, 3));

			platforms.add(new Platform(1360, 430, 220, 20, 0));

			platforms.add(new MovingPlatform(1700, 430, 130, 20, 220, 2));
			platforms.add(new Platform(2180, 430, 260, 20, 0));

			platforms.add(new AvoidingPlatform(2560, 430, 140, 20, 2));
			platforms.add(new Platform(3030, 430, 300, 20, 0));

			grabHook.add(new Hook(3500, 240));
			platforms.add(new Platform(3620, 430, 260, 20, 0));
			bullets.add(new Ball(3650, -150, 16, 2));

			platforms.add(new Platform(3900, 480, 420, 30, 0));
			platforms.add(new SmashingP(4000, 50, 100, 250, 3, 350, 40));
			platforms.add(new SmashingP(4125, 50, 100, 250, 3, 350, 40));

			platforms.add(new Platform(4320, 480, 500, 30, 0));
			platforms.add(new BlockingWall(4500, 330, 30, 170, 4, true));

			platforms.add(new Platform(4820, 480, 520, 30, 0));
			gEnemy.add(new GroundEnemy(4820, 460, 4));
			spikes.add(new SpikeTraps(5100, 480, 90, 1));

			platforms.add(new BlockingWall(5445, 150, 60, 200, 3, false));
			platforms.add(new Platform(5640, 480, 260, 30, 0));

			platforms.add(new VPlatform(6030, 450, 160, 20, 120, 0));
			platforms.add(new VPlatform(6310, 420, 160, 20, 120, 0));
			platforms.add(new VPlatform(6590, 450, 160, 20, 120, 0));
			bullets.add(new Ball(6300, -150, 16, 2));

			platforms.add(new Platform(6880, 480, 1400, 30, 0));
			platforms.add(new Platform(7250, 360, 160, 20, 0));
			platforms.add(new Platform(7700, 360, 160, 20, 0));

		} else if (level == 3) {

			platforms.add(new Platform(0, 480, 450, 30, 0));
			spikes.add(new SpikeTraps(250, 480, 105, 1));

			platforms.add(new Platform(600, 480, 380, 30, 0));
			gEnemy.add(new GroundEnemy(600, 460, 5));

			platforms.add(new Platform(1130, 440, 140, 20, 0));

			platforms.add(new MovingPlatform(1420, 440, 100, 20, 260, 3));
			platforms.add(new Platform(1930, 400, 110, 20, 0));

			platforms.add(new AvoidingPlatform(2180, 400, 110, 20, 3));
			platforms.add(new Platform(2630, 400, 300, 20, 0));
			spikes.add(new SpikeTraps(2720, 400, 105, 1));

			grabHook.add(new Hook(3090, 230));
			platforms.add(new Platform(3250, 430, 120, 20, 0));
			bullets.add(new Ball(3200, -150, 16, 2));

			platforms.add(new Platform(3390, 480, 460, 30, 0));
			platforms.add(new SmashingP(3500, 50, 80, 250, 4, 350, 50));
			platforms.add(new SmashingP(3605, 50, 80, 250, 4, 350, 50));
			platforms.add(new SmashingP(3710, 50, 80, 250, 4, 350, 50));

			platforms.add(new Platform(3850, 480, 520, 30, 0));
			platforms.add(new BlockingWall(4050, 330, 30, 170, 4, true));
			spikes.add(new SpikeTraps(4150, 480, 105, 1));

			platforms.add(new Platform(4370, 480, 480, 30, 0));
			gEnemy.add(new GroundEnemy(4370, 460, 6));
			spikes.add(new SpikeTraps(4600, 480, 105, 1));

			platforms.add(new BlockingWall(4970, 150, 50, 200, 3, false));
			bullets.add(new Ball(5000, -150, 16, 2));
			platforms.add(new Platform(5180, 480, 200, 30, 0));

			platforms.add(new VPlatform(5530, 450, 110, 20, 75, 0));
			platforms.add(new VPlatform(5790, 410, 110, 20, 75, 0));
			platforms.add(new VPlatform(6050, 450, 110, 20, 75, 0));
			platforms.add(new VPlatform(6310, 410, 110, 20, 75, 0));
			bullets.add(new Ball(5800, -150, 16, 2));
			bullets.add(new Ball(6150, -150, 16, 2));

			platforms.add(new Platform(6570, 450, 200, 20, 0));

			platforms.add(new Platform(6900, 480, 1500, 30, 0));
			platforms.add(new Platform(7250, 360, 160, 20, 0));
			platforms.add(new MovingPlatform(7650, 340, 140, 20, 200, 2));
			platforms.add(new Platform(8050, 360, 160, 20, 0));
			spikes.add(new SpikeTraps(7450, 480, 105, 1));
			spikes.add(new SpikeTraps(7900, 480, 105, 1));

		} else if (level == 4) {

			platforms.add(new Platform(0, 500, 1200, 50, 0));
			platforms.add(new Platform(0, 100, 40, 400, 0));
			platforms.add(new Platform(1160, 100, 40, 400, 0));
			platforms.add(new Platform(0, 0, 1200, 40, 0));

			platforms.add(new Platform(300, 380, 150, 20, 0));
			platforms.add(new Platform(750, 380, 150, 20, 0));

			aEnemys.add(new AgileEnemy(200, 300, 60, 60));
			aEnemys.add(new AgileEnemy(580, 300, 60, 60));
			aEnemys.add(new AgileEnemy(950, 300, 60, 60));

		} else if (level == 5) {

			yCameraLocked = true;
			platforms.add(new Platform(0, 500, 600, 30, 0));
			platforms.add(new Platform(700, 420, 200, 20, 0));
			platforms.add(new Platform(1000, 350, 150, 20, 0));

			platforms.add(new Platform(800, 280, 150, 20, 0));
			platforms.add(new Platform(550, 210, 140, 20, 0));
			platforms.add(new Platform(300, 140, 140, 20, 0));
			platforms.add(new Platform(100, 70, 130, 20, 0));
			platforms.add(new Platform(300, 0, 150, 20, 0));
			platforms.add(new Platform(500, -70, 140, 20, 0));
			platforms.add(new Platform(750, -140, 130, 20, 0));
			platforms.add(new Platform(600, -210, 120, 20, 0));
			platforms.add(new Platform(350, -280, 130, 20, 0));
			platforms.add(new Platform(150, -350, 150, 20, 0));

			lava.add(new Lava(1, 600, 300, -340, 700, 0));

		} else if (level == 6) {

			platforms.add(new Platform(0, 500, 600, 30, 180));
			gEnemy.add(new GroundEnemy(0, 500, 5));
			platforms.add(new Platform(200, 380, 160, 20, 0));
			platforms.add(new Platform(400, 280, 160, 20, 0));
			spikes.add(new SpikeTraps(400, 280, 80, 1));

			platforms.add(new Platform(700, 480, 400, 30, 0));

			grabHook.add(new Hook(1000, 200));

			platforms.add(new BlockingWall(1150, 350, 30, 180, 3, true));
			platforms.add(new AvoidingPlatform(1250, 420, 120, 20, 3));
			platforms.add(new AvoidingPlatform(1450, 320, 120, 20, 3));

			platforms.add(new BlockingWall(1650, 200, 30, 200, 3, false));
			platforms.add(new Platform(1750, 220, 180, 20, 3));
			gEnemy.add(new GroundEnemy(1750, 220, 6));

			bullets.add(new Ball(1900, -100, 16, 2));

			platforms.add(new MovingPlatform(1850, 150, 160, 25, 300, 2));
			platforms.add(new AvoidingPlatform(2000, 400, 130, 20, 3));
			platforms.add(new Platform(2200, 500, 350, 30, 0));

			platforms.add(new SmashingP(2300, 50, 100, 250, 3, 350, 20));
			platforms.add(new SmashingP(2420, 50, 100, 250, 3, 350, 40));

			platforms.add(new BlockingWall(2550, 380, 30, 160, 3, true));
			platforms.add(new BlockingWall(2650, 180, 30, 160, 3, false));
			platforms.add(new Platform(2750, 350, 140, 20, 0));

			grabHook.add(new Hook(3050, 150));

			platforms.add(new AvoidingPlatform(2950, 270, 110, 20, 3));
			platforms.add(new AvoidingPlatform(3150, 200, 110, 20, 2));
			platforms.add(new BlockingWall(3300, 320, 30, 180, 3, true));
			platforms.add(new Platform(3400, 480, 400, 30, 3));
			spikes.add(new SpikeTraps(3500, 480, 80, 1));

			platforms.add(new AvoidingPlatform(3900, 400, 130, 20, 3));
			bullets.add(new Ball(4000, -150, 16, 2));

			platforms.add(new AvoidingPlatform(4100, 300, 130, 20, 3));
			platforms.add(new BlockingWall(4300, 150, 30, 250, 3, false));
			platforms.add(new AvoidingPlatform(4400, 220, 120, 20, 3));
			platforms.add(new MovingPlatform(4550, 350, 160, 25, 250, 2));

			platforms.add(new SmashingP(4600, 0, 120, 180, 4, 300, 15 / 4));
			platforms.add(new BlockingWall(4750, 350, 30, 180, 3, true));
			platforms.add(new Platform(4850, 450, 350, 30, 0));
			gEnemy.add(new GroundEnemy(4900, 450, 6));

			platforms.add(new AvoidingPlatform(5300, 380, 120, 20, 3));
			platforms.add(new MovingPlatform(5500, 250, 140, 20, 400, 2));

			bullets.add(new Ball(5650, -200, 18, 3));

			platforms.add(new BlockingWall(5850, 120, 30, 280, 3, false));
			platforms.add(new AvoidingPlatform(6000, 420, 110, 20, 3));
			platforms.add(new MovingPlatform(6200, 300, 130, 20, 300, 2));
			platforms.add(new Platform(6450, 480, 380, 30, 0));

			platforms.add(new Platform(6600, 20, 400, 220, 3));

			platforms.add(new BlockingWall(6900, 300, 30, 200, 4, true));
			platforms.add(new AvoidingPlatform(7050, 220, 110, 20, 3));
			platforms.add(new AvoidingPlatform(7250, 180, 110, 20, 3));
			platforms.add(new MovingPlatform(7400, 320, 180, 25, 200, 3));
			platforms.add(new Platform(7700, 450, 500, 40, 0));

			platforms.add(new AvoidingPlatform(8300, 380, 110, 20, 3));
			platforms.add(new SmashingP(8500, 0, 150, 200, 4, 400, 10 / 4));
			platforms.add(new MovingPlatform(8700, 280, 150, 20, 350, 3));

			grabHook.add(new Hook(9150, 200));

			platforms.add(new BlockingWall(9000, 200, 30, 250, 4, true));
			platforms.add(new VPlatform(9100, 450, 400, 30, 150, 0));
			spikes.add(new SpikeTraps(9200, 450, 80, 1));

			bullets.add(new Ball(9400, -100, 16, 2));

			platforms.add(new AvoidingPlatform(9600, 320, 120, 20, 3));
			platforms.add(new SmashingP(9800, 50, 120, 220, 4, 380, 15 / 4));
			platforms.add(new Platform(10000, 420, 250, 30, 0));
			gEnemy.add(new GroundEnemy(10050, 360, 7));

			platforms.add(new Platform(10400, 480, 800, 50, 0));

		} else if (level == 7) {

			platforms.add(new Platform(0, 500, 1200, 50, 0));
			
			
			platforms.add(new Platform(0, 100, 40, 400, 0));
			platforms.add(new Platform(0, 50, 40, 400, 0));
			platforms.add(new Platform(1160, 100, 40, 400, 0));
			platforms.add(new Platform(0, 0, 1200, 40, 0));
			Portals portal1 = new Portals(300, 110, null);
			Portals portal2 = new Portals(750, 330, portal1);
			portal1.nextPortal = portal2;
			portals.add(portal1);
			portals.add(portal2);	
			platforms.add(new Platform(300, 380, 150, 20, 0));
			platforms.add(new Platform(300, 150, 150, 20, 0));
			platforms.add(new Platform(750, 380, 150, 20, 0));
			platforms.add(new Platform(750, 150, 150, 20, 0));
			bosses.add(new Boss1(50, 90, 45, 10, 1160 / 2, 380, 1160));
		}
	}

	public static int getPlayerX() {
		return playerX;
	}

	public static int getPlayerY() {
		return playerY;
	}

	public void playMusic(String soundPath) {
		music.setFile(soundPath);
		music.play();
		music.loop();
	}

	public  void stopMusic() {
		music.stop();
	}

	public void playHit(String soundPath) {
		hit.setFile(soundPath);
		hit.play();
	}

	public void stopHit() {
		hit.stop();
	}

	public Rectangle getPlayerBounds() {
		return new Rectangle(playerX, playerY, playerSize, playerSize);
	}

	public void startGameThread() {
		gameThread = new Thread(this);
		gameThread.start();
	}

	private void moveHorizontally(int totalDeltaX) {
		int step = totalDeltaX > 0 ? 1 : -1;
		int remaining = Math.abs(totalDeltaX);

		while (remaining > 0) {
			playerX += step;
			remaining--;

			Rectangle playerBounds = getPlayerBounds();
			for (Platform p : platforms) {
				if (p.getClass() == Platform.class) {
					continue;
				}
				if (blocksHorizontalMovement(playerBounds, p.getBounds())) {
					playerX -= step;
					dashVelocityX = 0;
					return;
				}
			}
		}
	}

	private boolean blocksHorizontalMovement(Rectangle playerBounds, Rectangle pBounds) {
		if (!playerBounds.intersects(pBounds))
			return false;

		int overlapTop = Math.max(playerBounds.y, pBounds.y);
		int overlapBottom = Math.min(playerBounds.y + playerBounds.height, pBounds.y + pBounds.height);
		int overlapY = overlapBottom - overlapTop;

		final int TOLERANCE = 2;
		return overlapY > TOLERANCE;
	}

	public boolean playerTookDamage() {
		if (playerDmgTimer > 0) {
			return false;
		}
		currentHealth--;
		playHit("/scream2.wav");
		playerDmgTimer = 60;
		return true;
	}

	@Override
	public void run() {

		double delta = 0;
		long lastTime = System.nanoTime();
		long currentTime;

		while (gameThread != null) {
			double drawInterval = 1000000000 / (double) FPS;
			currentTime = System.nanoTime();
			delta += (currentTime - lastTime) / drawInterval;
			lastTime = currentTime;

			if (delta >= 1) {
				update();
				repaint();
				delta--;

			}
		}
	}

	public static int getDir() {
		return playerFacingDirection;
	}

	public void update() {
		delayMenuButtons--;
		if ((gameState == startState || gameState == levelSelectState || gameState == keyBindState)
				&& keyH.startMenuPressed && delayMenuButtons <= 0) {
			delayMenuButtons = 30;
			gameState = playState;
			return;
		}

		if (fearGif) {
			return;
		}
//4200, 400
		if (playerX >= 4200 && playerY >= 450 && currentLevel == 1) {
			currentLevel = 2;
			applySaveData();
			if (levelAvailable < 2) {
				levelAvailable = 2;
				saveProgress();
			}
			loadLevel(currentLevel);
			msg.showFloatingMessage("Stage 2");
			return;

		} else if (currentLevel == 2) {
			if (!arenaSpawned && playerX >= 6950) {
				aEnemys.add(new AgileEnemy(7500, 300, 60, 60));
				arenaSpawned = true;
				msg.showFloatingMessage("OOPS!");
			}
			if (arenaSpawned && aEnemys.isEmpty()) {
				currentLevel = 3;
				applySaveData();
				if (levelAvailable < 3) {
					levelAvailable = 3;
					saveProgress();
				}
				loadLevel(currentLevel);
				msg.showFloatingMessage("Stage 3");
			}

		} else if (currentLevel == 3) {
			if (!arenaSpawned && playerX >= 6950) {
				aEnemys.add(new AgileEnemy(7550, 300, 60, 60));
				aEnemys.add(new AgileEnemy(8150, 300, 60, 60));
				arenaSpawned = true;
				msg.showFloatingMessage("Arena!");
			}
			if (arenaSpawned && aEnemys.isEmpty()) {
				currentLevel = 4;
				applySaveData();
				if (levelAvailable < 4) {
					levelAvailable = 4;
					saveProgress();
				}
				loadLevel(currentLevel);
				msg.showFloatingMessage("Stage 4");
			}

		} else if (currentLevel == 4 && aEnemys.size() == 0) {
			currentLevel = 5;
			applySaveData();
			if (levelAvailable < 5) {
				levelAvailable = 5;
				saveProgress();
			}
			loadLevel(currentLevel);
			msg.showFloatingMessage("Stage 5");

		} else if (currentLevel == 5 && playerY <= -400) {
			currentLevel = 6;
			applySaveData();
			if (levelAvailable < 6) {
				levelAvailable = 6;
				saveProgress();
			}
			loadLevel(currentLevel);
			msg.showFloatingMessage("Stage 6");

		} else if (currentLevel == 6 && playerX >= 10400) {
			currentLevel = 7;
			applySaveData();
			if (levelAvailable < 7) {
				levelAvailable = 7;
				saveProgress();
			}
			loadLevel(currentLevel);
			msg.showFloatingMessage("Stage 7");

		} else if (currentLevel == 7 && bosses.size() == 0) {
			msg.showFloatingMessage("GG!");
			if(!endStartet) {
				//currentHealth = 0;
				Final.start(currentHealth);
				endStartet = true;
			}
			
			if (waitForJumpScare && finals.size() == 0) {
				delayMenuButtons = 30;
				waitForJumpScare = false;
			}
			
			if (delayMenuButtons <= 0 && finals.size() == 0) {
				fearGif = true;
				jumpScare = true;
				stopMusic();
				playHit("/jumpScare.wav");
			}
		}

		if (gameState == gameOverState) {
			if (keyH.restartPressed) {
				playHit("/restart.wav");
				resetGame();
				loadLevel(currentLevel);
			}
			return;
		}

		if (gameState == startState) {
			if (keyH.menuUp && highlightMenu >= 2 && delayMenuButtons <= 0) {
				highlightMenu--;
				playHit("/up_down.wav");
				delayMenuButtons = 10;
			}
			if (keyH.menuDown && highlightMenu < msg.options.length && delayMenuButtons <= 0) {
				highlightMenu++;
				playHit("/up_down.wav");
				delayMenuButtons = 10;
			}
			if (keyH.menuContinue && delayMenuButtons <= 0) {
				delayMenuButtons = 15;
				switch (highlightMenu) {
				case 4:
					System.exit(0);
					break;
				case 2:
					gameState = keyBindState;
					break;
				case 3:
					System.out.println("Noch nicht verfügbar");
					break;
				case 1:
					gameState = levelSelectState;
					highlightMenu = 1;
					break;
				}
			}
			return;
		}

		if (gameState == levelSelectState) {
			applySaveData();

			if (keyH.menuUp && highlightMenu >= 2 && delayMenuButtons <= 0) {
				highlightMenu--;
				playHit("/up_down.wav");
				delayMenuButtons = 10;
			}
			if (keyH.menuDown && highlightMenu < msg.levels.length && delayMenuButtons <= 0) {
				highlightMenu++;
				playHit("/up_down.wav");
				delayMenuButtons = 10;
			}
			if (keyH.menuBack && delayMenuButtons <= 0) {
				gameState = startState;
				highlightMenu = 3;
				delayMenuButtons = 15;
			}
			if (keyH.menuContinue && delayMenuButtons <= 0 && highlightMenu <= levelAvailable) {
				currentLevel = highlightMenu;
				jumpScare = false;
				loadLevel(currentLevel);
				gameState = playState;
				highlightMenu = 1;
				delayMenuButtons = 15;
				lastTimeMs = System.currentTimeMillis();
			}
			return;
		}

		if (gameState == keyBindState) {
			if (keyH.menuDown && highlightIndex < 7 && delayMenuButtons <= 0) {
				highlightIndex += 1;
				delayMenuButtons = 10;
				playHit("/up_down.wav");
			}
			if (keyH.menuUp && highlightIndex >= 2 && delayMenuButtons <= 0) {
				highlightIndex -= 1;
				delayMenuButtons = 10;
				playHit("/up_down.wav");
			}
			if (keyH.menuContinue && delayMenuButtons <= 0) {
				oB.rebindKey(highlightIndex);
				keyH.interactPressed = false;
				delayMenuButtons = 10;
			}
			if (keyH.menuBack && delayMenuButtons <= 0) {
				gameState = startState;
			}
			return;
		}

		if (gameState == playState) {
			long currentTimeMs = System.currentTimeMillis();
			playTimeMs += (currentTimeMs - lastTimeMs);
			playerDmgTimer--;

			for (Lava l : lava) {
				l.update();
				if (l.getBounds().intersects(getPlayerBounds())) {
					playerTookDamage();
					playerY = l.y - playerSize;
					velocityY = jumpStrength;
					isGrounded = false;
				}
			}

			for (int i = lavaSparks.size() - 1; i >= 0; i--) {
				LavaFireball f = lavaSparks.get(i);
				f.update();
				if (!f.active) {
					lavaSparks.remove(i);
				} else if (f.getBounds().intersects(getPlayerBounds())) {
					playerTookDamage();
				}
			}

			for (int i = bosses.size() - 1; i >= 0; i--) {
				Boss1 b = bosses.get(i);
				b.update();
			}

			for (int i = explosions.size() - 1; i >= 0; i--) { 
				Explosion ex = explosions.get(i);
				ex.update();
				if(ex.getBounds().intersects(getPlayerBounds())) {
					playerTookDamage();
					currentHealth -= ex.damage;
				}
			}

			if (shootCooldown > 0) {
				shootCooldown--;
			}

			lastTimeMs = currentTimeMs;
			Skills.update();

			if (keyH.startMenuPressed && delayMenuButtons <= 0) {
				delayMenuButtons = 15;
				gameState = startState;
				highlightMenu = 1;
			}

			if (!isHooked) {
				for (Hook gh : grabHook) {
					if (gh.getDistance(playerX, playerY) <= 300) {
						msg.showFloatingMessage("-I-");

						if (keyH.interactPressed) {
							currentHook = gh;
							isHooked = true;
							keyH.interactPressed = false;
							break;
						}
					}
				}
			}

			if (isHooked && currentHook != null) {
				velocityY = 0;

				if (currentHook.getDistance(playerX, playerY) > 350) {
					isHooked = false;
					currentHook = null;
				} else {
					if (playerX > currentHook.x)
						playerX -= 5;
					else if (playerX < currentHook.x)
						playerX += 5;

					if (playerY > currentHook.y)
						playerY -= 7;
					else if (playerY < currentHook.y)
						playerY += 7;

					if (currentHook.getDistance(playerX, playerY) <= 25) {
						isHooked = false;
						currentHook = null;
						velocityY = -10;
					}
				}
			}

			ridingStone = null;
			for (Platform p : platforms) {
				if (p instanceof AvoidingPlatform) {
					((AvoidingPlatform) p).update(playerX, playerY);
				} else if (p instanceof BlockingWall) {
					((BlockingWall) p).update(playerX, playerY);
				} else if (p instanceof MovingPlatform) {
					((MovingPlatform) p).update();
				} else if (p instanceof SmashingP) {
					SmashingP sp = (SmashingP) p;
					int playerFeet = playerY + playerSize;
					boolean ridingOn = playerFeet >= sp.y - 2 && playerFeet <= sp.y + 6 && velocityY >= 0
							&& playerX + playerSize > sp.x && playerX < sp.x + sp.width;
					sp.update();
					if (ridingOn) {
						playerY = sp.y - playerSize;
						velocityY = 0;
						ridingStone = sp;
					}

					if (sp.isSmashingDown() && sp.getBounds().intersects(getPlayerBounds())
							&& playerY >= sp.y + sp.height - 5) {
						currentHealth = 0;
						msg.showFloatingMessage("Du bist Matsche");
						playHit("/angryStone.wav");
						gameState = gameOverState;
					}
				}
			}

			for (int i = platforms.size() - 1; i >= 0; i--) {
				Platform p = platforms.get(i);
				if (p instanceof VPlatform) {
					VPlatform vp = (VPlatform) p;
					if (vp.update()) {
						platforms.remove(i);
					}
				}
			}
			
			for (int i = 0; i < finals.size(); i++) {
				Final f = finals.get(i);
				f.update();
				if (f.getBounds().intersects(getPlayerBounds())) {
					finals.remove(i);
					explosions.add(new Explosion(playerX +playerSize/2, playerY-playerSize/2, 250, 250, 30, 1));
					finalProgress = true;
					}
				}
			

			for (Portals p : portals) {
				p.update();
				if (p.getBounds().intersects(getPlayerBounds())) {
					msg.showFloatingMessage("PORTAL! -i-");
					if (keyH.interactPressed && delayMenuButtons <= 0) {
						delayMenuButtons = 15;
						p.tp();
					}
				}
			}

			for (int i = aEnemys.size() - 1; i >= 0; i--) {
				AgileEnemy ae = aEnemys.get(i);
				ae.update();
				if (ae.att != null && ae.att.intersects(getPlayerBounds())) {
					playerTookDamage();
				}
				if (ae.health <= 0) {
					aEnemys.remove(i);
				}
			}

			for (ProjectileAE pj : aep) {
				pj.update();
				if (pj.getBounds().intersects(getPlayerBounds())) {
					playerTookDamage();
				}
			}
			
			for (int i = boss1Chaos.size() - 1; i >= 0; i--) {
				Boss_chaos bc = boss1Chaos.get(i);
				bc.update();
				if (bc.getBounds().intersects(getPlayerBounds())) {
					playerTookDamage();
					currentHealth -= 2;
				}
			}

			if (keyH.leftPressed && playerX > 0 && playerInAni == false) {
				playerFacingDirection = -1;

				if (keyH.dashPressed && Skills.performDash()) {
					dashVelocityX = dashStrength;
					msg.showFloatingMessage("DASH!");
				}

				moveHorizontally(-(playerSpeed + (int) dashVelocityX));
			} else if (keyH.rightPressed && playerInAni == false) {
				playerFacingDirection = 1;

				if (keyH.dashPressed && Skills.performDash()) {
					dashVelocityX = dashStrength;
					msg.showFloatingMessage("DASH!");
				}
				moveHorizontally(playerSpeed + (int) dashVelocityX);
			}

			if (isGrounded) {
				gravity = 0;
			} else {
				gravity = 0.5;
			}

			if (dashVelocityX > 0) {
				dashVelocityX -= dashBrake;
				gravity = 0;
				velocityY = 0;
				if (dashVelocityX < 0) {
					dashVelocityX = 0;
				}
			}

			velocityY += gravity;
			playerY += velocityY;
			isGrounded = false;

			if (ridingStone != null) {
				isGrounded = true;
				velocityY = 0;
			}

			if (dashVelocityX > 0) {
				directionImg = playerDashImg;
			} else if (keyH.leftPressed) {
				directionImg = PlayerWalkingAnimation.walkingLeft();
			} else if (keyH.rightPressed) {
				directionImg = PlayerWalkingAnimation.walkingRight();
			} else if (playerFacingDirection == 1 && keyH.shotPressed && shootCooldown <= 0) {
				fireballAniRight = true;
				playerInAni = true;
			} else if (playerFacingDirection == 0 && keyH.shotPressed && shootCooldown <= 0) {
				fireballAniLeft = true;
				playerInAni = true;
			} else {
				directionImg = playerImg;
			}

			if (playerInAni) {
				if (fireballAniRight) {
					directionImg = PlayerWalkingAnimation.castingFireballRight();
				}
				if (fireballAniLeft) {
					directionImg = PlayerWalkingAnimation.castingFireballLeft();
				}

				AniTimer--;
				if (AniTimer <= 0) {
					playerInAni = false;
					AniTimer = 30;
				}
			}

			Rectangle playerBounds = new Rectangle(playerX, playerY, playerSize, playerSize + 1);
			for (Platform p : platforms) {
				Rectangle pBounds = p.getBounds();
				if (playerBounds.intersects(pBounds)) {
					if (velocityY >= 0 && (playerY + playerSize - velocityY) <= p.y) {
						playerY = p.y - playerSize;
						isGrounded = true;
						velocityY = 0;
					}
					if (isGrounded) {
						if (p instanceof AvoidingPlatform) {
							moveHorizontally(((AvoidingPlatform) p).speed);
						} else if (p instanceof MovingPlatform) {
							moveHorizontally(((MovingPlatform) p).speed);
						} else if (p instanceof VPlatform) {
							((VPlatform) p).isPlayerStandingOn = true;
						}
					}
				}
			}

			if (playerY >= screenHeight - playerSize) {
				respawnOnNextPlatformLeft();
				msg.showFloatingMessage("DU BIST KACKE");
				fallen_multiplier++;
				playerTookDamage();

			}

			if (keyH.upPressed && isGrounded) {
				playHit("/jump.wav");
				velocityY = jumpStrength;
				isGrounded = false;
			}

			cameraX = playerX - (screenWidth / 2) + (playerSize / 2);
			if (cameraX < 0) {
				cameraX = 0;
			}
			cameraY = playerY - (screenHeight / 2) + (playerSize / 2);
			double playerCenterX = playerX + (playerSize / 2.0);
			double playerCenterY = playerY + (playerSize / 2.0);

			for (Ball bullet : bullets) {
				bullet.update(playerCenterX, playerCenterY);

				if (bullet.getBounds().intersects(getPlayerBounds())) {
					if (playerTookDamage()) {
						bullet.size = 0;
						msg.showFloatingMessage("No Hands");
					}
}
				}
			}

			if (keyH.shotPressed && shootCooldown == 0) {
				int bulletX = (playerFacingDirection == 1) ? playerX + playerSize : playerX - 10;
				int bulletY = playerY + (playerSize / 2) - 5;
				playerBullets.add(new Shot(bulletX, bulletY, playerFacingDirection));
				shootCooldown = SHOOT_DELAY;
				playHit("/fireBall.wav");
			}

			if (keyH.swordPressed && shootCooldown == 0) {
				int swordX = (playerFacingDirection == 1) ? playerX + playerSize : playerX - 16;
				int swordY = playerY;
				playerSword.add(new Sword(swordX, swordY));
				playHit("/slash-sword.wav");
				shootCooldown = SHOOT_DELAY;
			}

			for (int i = 0; i < boss1Lasers.size(); i++) {
				Boss1_Laser bl = boss1Lasers.get(i);
				bl.update();

				if (!boss1Lasers.contains(bl)) {
					i--;
					continue;
				}

				Shape laserShape = bl.getBounds();
				Area laserArea = new Area(laserShape);
				Area playerArea = new Area(getPlayerBounds());

				laserArea.intersect(playerArea);
				if (!laserArea.isEmpty()) {
					if (playerTookDamage()) {
						msg.showFloatingMessage("No Hands");
					}
				}
			}

			for (int i = 0; i < playerBullets.size(); i++) {
				Shot pb = playerBullets.get(i);
				pb.update();

				for (Ball bullet : bullets) {
					if (bullet.getBounds().intersects(pb.getBounds())) {
						bullet.size = 0;
						pb.active = false;
						break;
					}
				}
				for (AgileEnemy ae : aEnemys) {
					if (ae.getBounds().intersects(pb.getBounds())) {
						ae.health--;
						pb.active = false;
					}
				}
				
				for (Boss1 b : bosses) {
					if (b.getBounds().intersects(pb.getBounds())) {
						b.takeDamage(1);
						pb.active = false;
						
					}
				}

				if (!pb.active) {
					playerBullets.remove(i);
					i--;
				}
			}

			for (int j = 0; j < playerSword.size(); j++) {
				Sword sw = playerSword.get(j);
				sw.update();

				for (Ball bullet : bullets) {
					if (bullet.getBounds().intersects(sw.getBounds())) {
						bullet.size = 0;
						sw.active = false;
						break;
					}
				}
				for (AgileEnemy ae : aEnemys) {
					if (ae.getBounds().intersects(sw.getBounds())) {
						ae.health--;
						sw.active = false;
					}
				}
				for (Boss1 b : bosses) {
					if (b.getBounds().intersects(sw.getBounds())) {
						b.takeDamage(5);
						sw.active = false;
						
					}
				}

				if (!sw.active) {
					playerSword.remove(j);
					j--;
				}
			}

			for (int i = gEnemy.size() - 1; i >= 0; i--) {
				GroundEnemy ge = gEnemy.get(i);
				ge.update(platforms);

				boolean enemyDestroyed = false;

				if (getPlayerBounds().intersects(ge.getBounds())) {
					playerTookDamage();
				}

				for (Sword sw : playerSword) {
					if (sw.getBounds().intersects(ge.getBounds())) {
						enemyDestroyed = true;
						break;
					}
				}
				if (!enemyDestroyed) {
					for (int j = playerBullets.size() - 1; j >= 0; j--) {
						Shot pb = playerBullets.get(j);
						if (pb.getBounds().intersects(ge.getBounds())) {
							enemyDestroyed = true;
							pb.active = false;
							break;
						}
					}
				}

				if (enemyDestroyed) {
					gEnemy.remove(i);
				}
			}

			for (SpikeTraps spike : spikes) {
				spike.update();
				if (getPlayerBounds().intersects(spike.getBounds())) {
					playerTookDamage();
				}
			}

			if (currentHealth <= 0 && !endStartet) {
				playHit("/gameOver.wav");
				gameState = gameOverState;
			}
		}
	


	public void respawnOnNextPlatformLeft() {
		Platform targetPlatform = null;
		int closestX = -1;

		for (Platform p : platforms) {
			int platformRightEdge = p.x + p.width;

			if (platformRightEdge <= playerX && platformRightEdge > closestX) {
				closestX = platformRightEdge;
				targetPlatform = p;
			}
		}
		if (targetPlatform != null) {
			playerX = (targetPlatform.x + targetPlatform.width) - playerSize - 20;
			playerY = targetPlatform.y - playerSize - 10;
		} else {
			playerX = 100;
			playerY = 100;
		}

		velocityY = 0;
	}

	public void resetGame() {
		playerX = 100;
		playerY = 100;
		velocityY = 0;
		fallen_multiplier = 1;
		currentHealth = maxHealth;
		playTimeMs = 0;
	
		platforms.clear();
		spikes.clear();
		gEnemy.clear();
		aEnemys.clear();
		lava.clear();
		lavaSparks.clear();
		bullets.clear();
		aep.clear();
		bosses.clear();
		portals.clear();
		boss1Lasers.clear();
		explosions.clear();
		boss1Chaos.clear();
		bosses.clear();

		for (Ball bullet : bullets) {
			bullet.reset();
		}

		gameState = playState;
	}

	private void drawPlayTime(Graphics2D g2) {
		long totalSeconds = playTimeMs / 1000;
		long minutes = totalSeconds / 60;
		long seconds = totalSeconds % 60;

		String timeText = String.format("%02d:%02d", minutes, seconds);

		g2.setFont(g2.getFont().deriveFont(java.awt.Font.BOLD, 20F));
		g2.setColor(Color.WHITE);

		int textWidth = g2.getFontMetrics().stringWidth(timeText);
		int margin = 20;
		int x = screenWidth - textWidth - margin;
		int y = screenHeight - margin;

		g2.drawString(timeText, x, y);
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;

		int bgCameraX = (int) (cameraX * 0.2);
		if (backgroundImg != null) {
			g2.translate(-bgCameraX, 0);

			int bgWidth = backgroundImg.getWidth();
			for (int x = -bgWidth; x < screenWidth + cameraX; x += bgWidth) {
				g2.drawImage(backgroundImg, x, 0, 15716, 1000, null);
			}
			g2.translate(bgCameraX, 0);
		}
		if (yCameraLocked) {
			g2.translate(-cameraX, -cameraY);
		} else {
			g2.translate(-cameraX, 0);
		}

		for (SpikeTraps spike : spikes) {
			spike.draw(g2);
		}

		for (Platform p : platforms) {
			if (p instanceof AvoidingPlatform || p instanceof BlockingWall || p instanceof MovingPlatform
					|| p instanceof VPlatform || p instanceof SmashingP) {
				p.draw(g2);
			} else if (platformImg != null) {
				//g2.drawImage(platformImg, p.x, p.y, p.width, p.height, null);
				p.draw(g2);
			} else {
				p.draw(g2);
			}
		}
		for (Ball bullet : bullets) {
			bullet.draw(g2);
		}

		if (directionImg != null) {
			g2.drawImage(directionImg, playerX, playerY, playerSize, playerSize, null);
		} else {
			g2.setColor(java.awt.Color.WHITE);
			g2.fillRect(playerX, playerY, playerSize, playerSize);
		}

		for (Boss1_Laser bl : boss1Lasers) {
			bl.draw(g2);

		}

		for (Boss1 b : bosses) {
			b.draw(g2);
		}
		for (Explosion ex : explosions) {
			ex.draw(g2);
		}

		for (Hook gh : grabHook) {
			gh.draw(g2);
		}

		for (GroundEnemy ge : gEnemy) {
			ge.draw(g2);
		}

		msg.drawFloating(g2, playerX, playerY, playerSize, fallen_multiplier);
		for (Shot pb : playerBullets) {
			pb.draw1(g2);
		}
		for (AgileEnemy enemies : aEnemys) {
			enemies.draw(g2);
		}
		
		for (Portals p : portals) {
			p.draw(g2);
		}
		for (ProjectileAE pj : aep) {
			pj.draw(g2);
		}
		for (Boss_chaos bc : boss1Chaos) {
			bc.draw(g2);
		}
		for (Sword sw : playerSword) {
			sw.draw1(g2);
		}

		for (Lava l : lava)
			l.draw(g2);
		for (LavaFireball f : lavaSparks)
			f.draw(g2);
		for (Final f : finals)
			f.draw(g2);
		if (yCameraLocked) {
			g2.translate(cameraX, cameraY);
		} else {
			g2.translate(cameraX, 0);
		}

		drawPlayTime(g2);
		if(!endStartet) {
			HealthBar.display(currentHealth, g2);
		}

		if (gameState == gameOverState) {
			msg.drawGameOverScreen(g2);
		}
		if (gameState == startState) {
			msg.startScreen(g2, highlightMenu);
		}
		if (gameState == keyBindState) {
			oB.optionScreen(g2, highlightIndex);
		}
		if (gameState == levelSelectState) {
			msg.levelScreen(g2, highlightMenu);
		}
		if (fearGif && cutsceneGif != null) {
			g2.drawImage(cutsceneGif, 0, 0, screenWidth, screenHeight, this);
		}
		if (currentLevel == 3 && gEnemy.size() == 0 && jumpScare) {
			g2.drawImage(cutsceneGif, 0, 0, screenWidth, screenHeight, this);
		}
		g2.dispose();
	}
}