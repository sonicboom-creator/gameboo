import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.net.URI;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Random;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;

public class Main extends JFrame {

    private static final int MENU = 0;
    private static final int GAME = 1;
    private static final int SETTINGS = 2;
    private static final int WIN = 3;
    private static final int LOSE = 4;
    private static final int LEVEL_SELECT = 5;

    public BufferedImage bg;
    public BufferedImage button_start;
    public BufferedImage button_setting;
    public BufferedImage button_exit;
    public BufferedImage gameBackgroundImage;
    public BufferedImage playerImage;
    public BufferedImage enemyImage;
    public BufferedImage npcImage;
    public BufferedImage platformImage;
    public BufferedImage coinImage;
    public BufferedImage exitImage;

    private static final String COIN_PATH = "C:/My game/images/Без названия37.png";
    private static final String EXIT_PATH = "C:/My game/images/Без названия32.png";

    public static final int WORLD_WIDTH = 3600;
    public int cameraX;
    public int coinCount;
    public boolean exitUnlocked;
    public ArrayList<Coin> coins = new ArrayList<>();
    public LevelExit levelExit;

    private static final String MENU_BG_PATH = "C:/My game/images/1 (1).jpg";
    private static final String GAME_BG_PATH = "C:/My game/images/3 (1).jpg";
    private static final String START_BUTTON_PATH = "C:/My game/images/pixel-game-button-collection-colorful-260nw-2675896493(6).jpg";
    private static final String SETTINGS_BUTTON_PATH = "C:/My game/images/pixel-game-button-collection-colorful-260nw-2675896493 (4).jpg";
    private static final String EXIT_BUTTON_PATH = "C:/My game/images/pixel-game-button-collection-colorful-260nw-2675896493 (5).jpg";
    private static final String PLAYER_PATH = "C:/My game/images/главный персонаж.png";
    private static final String ENEMY_PATH = "C:/My game/images/Без названия29.png";
    private static final String NPC_PATH = "C:/My game/images/Без названия40.png";
    private static final String PLATFORM_PATH = "C:/My game/images/Без названия39.png";

    private static final boolean REMOVE_WHITE_SPRITE_BACKGROUND = true;

    public int gameState = MENU;

    public int windowWidth = 1200;
    public int windowHeight = 900;

    public Player player;
    public Enemy enemy;

    public ArrayList<Platform> platforms = new ArrayList<>();
    public ArrayList<Projectile> projectiles = new ArrayList<>();
    public ArrayList<Particle> particles = new ArrayList<>();
    public ArrayList<NPC> npcs = new ArrayList<>();

    public Timer timer;
    private JPanel gamePanel;
    public Random random = new Random();

    public boolean left;
    public boolean right;
    public boolean crouching;
    public boolean attackPressed;
    public boolean paused;

    public int score;
    public int menuSelection;
    public int settingsVolume = 5;
    public int settingsDifficulty = 1;
    public int selectedLevel = 1;

    public String message = "";
    public int messageTimer;
    public String[] guideDialogue = {
        "Ноунейм: Хай, путешественник!",
        "Ноунейм: Я тебя уже заждался.",
        "Ноунейм: Удачи тебе выжить ♥",
    };
    public int guideDialogueIndex;

    public boolean bossDialogueOpen;
    public int bossDialogueIndex;
    public String[] bossDialogue = {
        "Главный герой: Наконец-то я тебя нашел",
        "Босс: Ты слишком долго добирался сюда, странник",
        "Главный герой: Зачем ты всё это устроил?",
        "Босс: Ты действительно уверен, что сможешь понять?",
        "Главный герой: Я пришел, чтобы остановить тебя",
        "Босс: Тогда докажи,что достоин бросить мне вызов!!!"
    };

    MouseListener ml = new MouseListener() {
        @Override
        public void mouseClicked(MouseEvent e) {
            int mouseX = e.getX();
            int mouseY = e.getY();

            if (gameState == MENU) {
                if (inside(mouseX, mouseY, 880, 350, 150, 70)) {
                    gameState = LEVEL_SELECT;
                }
                if (inside(mouseX, mouseY, 880, 550, 150, 70)) {
                    gameState = SETTINGS;
                }
                if (inside(mouseX, mouseY, 880, 750, 150, 70)) {
                    System.exit(0);
                }
            } else if (gameState == LEVEL_SELECT) {
                if (inside(mouseX, mouseY, 350, 350, 200, 100)) {
                    selectedLevel = 1;
                    startGame();
                }
                if (inside(mouseX, mouseY, 650, 350, 200, 100)) {
                    selectedLevel = 2;
                    startGame();
                }
                if (inside(mouseX, mouseY, 450, 650, 300, 70)) {
                    gameState = MENU;
                }
            } else if (gameState == SETTINGS) {
                if (inside(mouseX, mouseY, 450, 650, 300, 70)) {
                    gameState = MENU;
                }
            } else if (gameState == GAME && paused) {
                if (inside(mouseX, mouseY, 450, 400, 300, 65)) {
                    paused = false;
                }
                if (inside(mouseX, mouseY, 450, 490, 300, 65)) {
                    paused = false;
                    gameState = MENU;
                }
                if (inside(mouseX, mouseY, 450, 580, 300, 65)) {
                    paused = false;
                    gameState = LEVEL_SELECT;
                }
            } else if (gameState == WIN || gameState == LOSE) {
                if (inside(mouseX, mouseY, 450, 550, 300, 70)) {
                    startGame();
                }
                if (inside(mouseX, mouseY, 450, 650, 300, 70)) {
                    gameState = MENU;
                }
            }
            gamePanel.repaint();
        }

        @Override public void mousePressed(MouseEvent e) {}
        @Override public void mouseReleased(MouseEvent e) {}
        @Override public void mouseEntered(MouseEvent e) {}
        @Override public void mouseExited(MouseEvent e) {}
    };

    KeyListener kl = new KeyListener() {
        @Override
        public void keyPressed(KeyEvent e) {
            int code = e.getKeyCode();

            if (gameState == MENU) {
                if (code == KeyEvent.VK_DOWN) {
                    menuSelection = (menuSelection + 1) % 3;
                }
                if (code == KeyEvent.VK_UP) {
                    menuSelection = (menuSelection + 2) % 3;
                }
                if (code == KeyEvent.VK_ENTER) {
                    selectMenuItem();
                }
            } else if (gameState == GAME) {
                handleGameKeyPressed(code);
            } else if (gameState == SETTINGS) {
                handleSettingsKeyPressed(code);
            } else if (gameState == LEVEL_SELECT) {
                if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_RIGHT) {
                    selectedLevel = selectedLevel == 1 ? 2 : 1;
                }
                if (code == KeyEvent.VK_ENTER) {
                    startGame();
                }
                if (code == KeyEvent.VK_ESCAPE) {
                    gameState = MENU;
                }
            } else if (gameState == WIN || gameState == LOSE) {
                if (code == KeyEvent.VK_ENTER) {
                    startGame();
                }
                if (code == KeyEvent.VK_ESCAPE) {
                    gameState = MENU;
                }
            }
            gamePanel.repaint();
        }

        @Override
        public void keyReleased(KeyEvent e) {
            int code = e.getKeyCode();
            if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) left = false;
            if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) right = false;
            if (code == KeyEvent.VK_S) crouching = false;
            if (code == KeyEvent.VK_J) attackPressed = false;
        }

        @Override public void keyTyped(KeyEvent e) {}
    };

    public Main() {
        loadImages();

        gamePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    renderGame(g2);
                } finally {
                    g2.dispose();
                }
            }
        };

        gamePanel.setPreferredSize(new Dimension(windowWidth, windowHeight));
        gamePanel.setDoubleBuffered(true);
        gamePanel.addMouseListener(ml);
        gamePanel.addKeyListener(kl);
        gamePanel.setFocusable(true);

        setContentPane(gamePanel);
        pack();
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Игра");
        setLocationRelativeTo(null);
        setVisible(true);
        gamePanel.requestFocusInWindow();

        timer = new Timer(16, e -> gameLoop());
        timer.start();
    }

    public void loadImages() {
        bg = loadImage(MENU_BG_PATH);
        gameBackgroundImage = loadImage(GAME_BG_PATH);
        button_start = loadImage(START_BUTTON_PATH);
        button_setting = loadImage(SETTINGS_BUTTON_PATH);
        button_exit = loadImage(EXIT_BUTTON_PATH);
        playerImage = loadSprite(PLAYER_PATH);
        npcImage = loadSprite(NPC_PATH);
        enemyImage = loadSprite(ENEMY_PATH);
        platformImage = loadImage(PLATFORM_PATH);
        coinImage = loadSprite(COIN_PATH);
        exitImage = loadSprite(EXIT_PATH);

    }

    private BufferedImage loadImage(String path) {
        if (path == null || path.trim().isEmpty()) {
            return null;
        }
        String source = path.trim();
        if (source.startsWith("https://github.com/") && source.contains("/blob/")) {
            source = source.replace("https://github.com/", "https://raw.githubusercontent.com/")
                           .replaceFirst("/blob/", "/");
        }
        try {
            BufferedImage image;
            if (source.startsWith("https://") || source.startsWith("http://")) {
                URLConnection connection = URI.create(source).toURL().openConnection();
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                try (InputStream input = connection.getInputStream()) {
                    image = ImageIO.read(input);
                }
            } else {
                File file = new File(source);
                if (!file.isFile()) {
                    System.err.println("[Картинки] Файл не найден: " + file.getAbsolutePath());
                    return null;
                }
                image = ImageIO.read(file);
            }
            if (image == null) {
                System.err.println("[Картинки] Это не PNG/JPG или файл повреждён: " + source);
                return null;
            }
            System.out.println("[Картинки] Загружено: " + source + " (" + image.getWidth() + "x"
                + image.getHeight() + ", "
                + (image.getColorModel().hasAlpha() ? "есть прозрачность" : "нет прозрачности") + ")");
            return image;
        } catch (Exception e) {
            System.err.println("[Картинки] Не удалось загрузить: " + source);
            System.err.println("[Картинки] Причина: " + e.getMessage());
            return null;
        }
    }

    private BufferedImage loadSprite(String path) {
        BufferedImage image = loadImage(path);
        if (image == null || !REMOVE_WHITE_SPRITE_BACKGROUND) {
            return image;
        }
        return removeEdgeWhiteBackground(image);
    }

    private BufferedImage removeEdgeWhiteBackground(BufferedImage original) {
        int w = original.getWidth();
        int h = original.getHeight();
        long count = (long) w * h;
        if (count > 16000000L) {
            return original;
        }
        int[] pixels = original.getRGB(0, 0, w, h, null, 0, w);

        for (int pixel : pixels) {
            if ((pixel >>> 24) != 255) {
                return original;
            }
        }
        int whiteBorder = 0;
        int borderSize = 2 * w + 2 * Math.max(0, h - 2);
        for (int x = 0; x < w; x++) {
            if (isNearWhite(pixels[x])) whiteBorder++;
            if (h > 1 && isNearWhite(pixels[(h - 1) * w + x])) whiteBorder++;
        }
        for (int y = 1; y < h - 1; y++) {
            if (isNearWhite(pixels[y * w])) whiteBorder++;
            if (w > 1 && isNearWhite(pixels[y * w + w - 1])) whiteBorder++;
        }
        if (whiteBorder < Math.max(1, borderSize / 4)) {
            return original;
        }
        boolean[] visited = new boolean[pixels.length];
        int[] queue = new int[pixels.length];
        int head = 0;
        int tail = 0;
        for (int x = 0; x < w; x++) {
            int top = x;
            int bottom = (h - 1) * w + x;
            if (!visited[top] && isNearWhite(pixels[top])) {
                visited[top] = true;
                queue[tail++] = top;
            }
            if (!visited[bottom] && isNearWhite(pixels[bottom])) {
                visited[bottom] = true;
                queue[tail++] = bottom;
            }
        }
        for (int y = 1; y < h - 1; y++) {
            int left = y * w;
            int right = left + w - 1;
            if (!visited[left] && isNearWhite(pixels[left])) {
                visited[left] = true;
                queue[tail++] = left;
            }
            if (!visited[right] && isNearWhite(pixels[right])) {
                visited[right] = true;
                queue[tail++] = right;
            }
        }
        while (head < tail) {
            int p = queue[head++];

            pixels[p] = 0x00000000;
            int x = p % w;
            int y = p / w;
            if (x > 0) {
                int n = p - 1;
                if (!visited[n] && isNearWhite(pixels[n])) {
                    visited[n] = true;
                    queue[tail++] = n;
                }
            }
            if (x + 1 < w) {
                int n = p + 1;
                if (!visited[n] && isNearWhite(pixels[n])) {
                    visited[n] = true;
                    queue[tail++] = n;
                }
            }
            if (y > 0) {
                int n = p - w;
                if (!visited[n] && isNearWhite(pixels[n])) {
                    visited[n] = true;
                    queue[tail++] = n;
                }
            }
            if (y + 1 < h) {
                int n = p + w;
                if (!visited[n] && isNearWhite(pixels[n])) {
                    visited[n] = true;
                    queue[tail++] = n;
                }
            }
        }
        if (tail > 0) {
            BufferedImage cleaned = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            cleaned.setRGB(0, 0, w, h, pixels, 0, w);
            System.out.println("[Картинки] Удалён белый фон по краям: " + tail + " пикселей");
            return cleaned;
        }
        return original;
    }

    private static boolean isNearWhite(int pixel) {
        int r = (pixel >>> 16) & 255;
        int g = (pixel >>> 8) & 255;
        int b = pixel & 255;
        return r >= 235 && g >= 235 && b >= 235;
    }

    public boolean inside(int x, int y, int rx, int ry, int rw, int rh) {
        return x >= rx && x <= rx + rw && y >= ry && y <= ry + rh;
    }

    public void selectMenuItem() {
        if (menuSelection == 0) {
            gameState = LEVEL_SELECT;
        } else if (menuSelection == 1) {
            gameState = SETTINGS;
        } else {
            System.exit(0);
        }
    }

    public void handleGameKeyPressed(int code) {

        if (bossDialogueOpen) {
            if (code == KeyEvent.VK_E || code == KeyEvent.VK_ENTER) {
                advanceBossDialogue();
            }
            return;
        }

        if (code == KeyEvent.VK_ESCAPE) {
            paused = !paused;
            return;
        }
        if (paused) {
            return;
        }
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) left = true;
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) right = true;
        if (code == KeyEvent.VK_S) crouching = true;
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_SPACE || code == KeyEvent.VK_UP) {
            player.jump();
        }
        if (code == KeyEvent.VK_J && !attackPressed) {
            player.attack(enemy, particles);
            attackPressed = true;
        }
        if (code == KeyEvent.VK_H) {
            player.usePotion();
        }

        if (code == KeyEvent.VK_E) {
            interactWithBossOrNPC();
        }
    }

    public void interactWithBossOrNPC() {
        if (enemy != null && enemy.health > 0
                && enemy.getBounds().intersects(player.getInteractionBounds())) {
            bossDialogueOpen = true;
            bossDialogueIndex = 0;
            return;
        }
        interactWithNPC();
    }

    public void advanceBossDialogue() {
        if (bossDialogueIndex < bossDialogue.length - 1) {
            bossDialogueIndex++;
        } else {
            bossDialogueOpen = false;
            bossDialogueIndex = 0;
        }
    }

    public void handleSettingsKeyPressed(int code) {
        if (code == KeyEvent.VK_ESCAPE || code == KeyEvent.VK_ENTER) {
            gameState = MENU;
        }
        if (code == KeyEvent.VK_LEFT) settingsVolume = Math.max(0, settingsVolume - 1);
        if (code == KeyEvent.VK_RIGHT) settingsVolume = Math.min(10, settingsVolume + 1);
        if (code == KeyEvent.VK_UP) settingsDifficulty = Math.min(2, settingsDifficulty + 1);
        if (code == KeyEvent.VK_DOWN) settingsDifficulty = Math.max(0, settingsDifficulty - 1);
    }

    public void startGame() {
        player = new Player(100, 640);
        player.sprite = playerImage;
        platforms.clear();
        projectiles.clear();
        particles.clear();
        npcs.clear();
        coins.clear();
        enemy = null;
        levelExit = null;
        cameraX = 0;
        coinCount = 0;
        exitUnlocked = false;

        createLevel();

        score = 0;
        paused = false;
        left = false;
        right = false;
        crouching = false;
        attackPressed = false;
        message = "";
        messageTimer = 0;
        bossDialogueOpen = false;
        bossDialogueIndex = 0;
        gameState = GAME;
        gamePanel.requestFocusInWindow();
    }

    public void createLevel() {

        platforms.add(new Platform(0, 750, WORLD_WIDTH, 100));
        NPC guideNPC = new NPC(175, 675, 3);
        guideNPC.width = 60;
        guideNPC.height = 75;
        guideNPC.sprite = npcImage;
        npcs.add(guideNPC);

        platforms.add(new Platform(220, 620, 180, 22));
        platforms.add(new Platform(500, 520, 190, 22));
        platforms.add(new Platform(800, 620, 190, 22));
        platforms.add(new Platform(1080, 500, 180, 22));

        platforms.add(new Platform(1390, 610, 190, 22));
        platforms.add(new Platform(1680, 500, 200, 22));
        platforms.add(new Platform(1980, 610, 190, 22));
        platforms.add(new Platform(2260, 490, 200, 22));

        platforms.add(new Platform(2540, 610, 190, 22));
        platforms.add(new Platform(2810, 520, 190, 22));
        platforms.add(new Platform(3070, 610, 210, 22));

        addCoins(300, 565);
        addCoins(580, 465);
        addCoins(900, 565);
        addCoins(1150, 445);
        addCoins(1460, 555);
        addCoins(1760, 445);
        addCoins(2070, 555);
        addCoins(2340, 435);
        addCoins(2620, 555);
        addCoins(2890, 465);

        enemy = new Enemy(3260, 650);
        enemy.sprite = enemyImage;
        enemy.patrolLeft = 3150;
        enemy.patrolRight = 3450;

        levelExit = new LevelExit(3500, 650, exitImage);

        for (Platform platform : platforms) {
            platform.sprite = platformImage;
        }
    }

    public void addCoins(int x, int y) {
        for (int i = 0; i < 3; i++) {
            coins.add(new Coin(x + i * 32, y, coinImage));
        }
    }

    public void interactWithNPC() {
        Rectangle interactionBounds = player.getInteractionBounds();

        for (NPC npc : npcs) {
            if (npc.getBounds().intersects(interactionBounds)) {
                if (npc.type == 3) {
                    if (guideDialogueIndex < guideDialogue.length) {
                        message = guideDialogue[guideDialogueIndex];
                        guideDialogueIndex++;
                        messageTimer = 100000;
                    } else {
                        message = "";
                        messageTimer = 0;
                        guideDialogueIndex = 0;
                    }
                    return;
                }
                if (!npc.used) {
                    if (npc.type == 1) {
                        player.potions++;
                        message = "You received a potion!";
                    } else {
                        message = "Be careful! There is danger ahead.";
                    }
                    npc.used = true;
                    messageTimer = 180;
                } else {
                    message = "I have nothing more for you.";
                    messageTimer = 120;
                }
                return;
            }
        }
        message = "";
        messageTimer = 0;
    }

    public void gameLoop() {

        if (gameState != GAME || paused || bossDialogueOpen) {
            gamePanel.repaint();
            return;
        }

        updatePlayer();
        updateEnemy();
        updateProjectiles();
        updateParticles();
        updateNPCs();
        updateCoins();
        updateCamera();
        updateWorldChecks();

        if (messageTimer > 0) messageTimer--;

        gamePanel.repaint();
    }

    public void updatePlayer() {
        player.left = left;
        player.right = right;
        player.crouching = crouching;
        player.update(platforms, WORLD_WIDTH, windowHeight);
        if (player.health <= 0) gameState = LOSE;
    }

    public void updateEnemy() {
        if (enemy == null || enemy.health <= 0) return;

        enemy.update(player, platforms, projectiles);

        if (enemy.touches(player.getBounds()) && enemy.attackReady()) {
            player.takeDamage(enemy.damage);
            enemy.markAttack();
            createDamageParticles(player.x + player.width / 2, player.y + 20, Color.RED);
        }
    }

    public void updateProjectiles() {
        Rectangle playerBounds = player.getBounds();

        for (int i = projectiles.size() - 1; i >= 0; i--) {
            Projectile projectile = projectiles.get(i);
            projectile.update();

            if (projectile.isOutside(WORLD_WIDTH, windowHeight)) {
                projectiles.remove(i);
            } else if (projectile.fromEnemy && projectile.getBounds().intersects(playerBounds)) {
                player.takeDamage(projectile.damage);
                createDamageParticles(player.x, player.y, Color.ORANGE);
                projectiles.remove(i);
            }
        }
    }

    public void updateParticles() {
        for (int i = particles.size() - 1; i >= 0; i--) {
            Particle particle = particles.get(i);
            particle.update();
            if (particle.life <= 0) particles.remove(i);
        }
    }

    public void updateNPCs() {
        for (NPC npc : npcs) npc.update();
    }

    public void updateCoins() {
        Rectangle playerBounds = player.getBounds();

        for (int i = coins.size() - 1; i >= 0; i--) {
            Coin coin = coins.get(i);
            if (!coin.collected && coin.getBounds().intersects(playerBounds)) {
                coin.collected = true;
                coinCount++;
                score += 10;
                createDamageParticles(coin.x + 10, coin.y + 10, new Color(255, 220, 50));
            }
            if (coin.collected) coins.remove(i);
        }
    }

    public void updateCamera() {
        int target = player.x + player.width / 2 - windowWidth / 2;
        cameraX = Math.max(0, Math.min(WORLD_WIDTH - windowWidth, target));
    }

    public void updateWorldChecks() {
        if (enemy != null && enemy.health <= 0 && !enemy.rewardGiven) {
            score += 100;
            enemy.rewardGiven = true;
            exitUnlocked = true;
            createDamageParticles(enemy.x + 20, enemy.y + 20, Color.YELLOW);
            message = "The exit is open! Find it at the end of the level.";
            messageTimer = 220;
        }

        if (player.y > windowHeight + 100) player.takeDamage(1000);

        if (exitUnlocked && levelExit != null
                && levelExit.getBounds().intersects(player.getBounds())) {
            gameState = WIN;
        }
    }

    public void createDamageParticles(int x, int y, Color color) {
        for (int i = 0; i < 12; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 1 + random.nextDouble() * 4;
            double vx = Math.cos(angle) * speed;
            double vy = Math.sin(angle) * speed;
            particles.add(new Particle(x, y, vx, vy, color));
        }
    }

    private void renderGame(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (gameState == MENU) {
            drawMenu(g2);
        } else if (gameState == GAME) {
            drawGame(g2);
            if (paused) drawPause(g2);
        } else if (gameState == SETTINGS) {
            drawSettings(g2);
        } else if (gameState == WIN) {
            drawEndScreen(g2, true);
        } else if (gameState == LOSE) {
            drawEndScreen(g2, false);
        } else if (gameState == LEVEL_SELECT) {
            drawLevelSelection(g2);
        }
    }

    public void drawMenu(Graphics2D g) {
        drawBackground(g);
        g.setColor(new Color(15, 20, 35, 170));
        g.fillRoundRect(760, 170, 390, 660, 35, 35);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 58));
        g.drawString("ИГРА", 120, 170);

        drawMenuButton(g, button_start, "PLAY", 880, 350, menuSelection == 0);
        drawMenuButton(g, button_setting, "SETTINGS", 880, 550, menuSelection == 1);
        drawMenuButton(g, button_exit, "EXIT", 880, 750, menuSelection == 2);

        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString("Use mouse or arrows and Enter", 780, 250);
        g.drawString("A small platform adventure", 780, 290);
    }

    public void drawBackground(Graphics2D g) {
        if (bg != null) {
            g.drawImage(bg, 0, 0, windowWidth, windowHeight, this);
        } else {
            g.setPaint(new java.awt.GradientPaint(0, 0, new Color(20, 35, 75),
                0, windowHeight, new Color(90, 150, 190)));
            g.fillRect(0, 0, windowWidth, windowHeight);
            g.setColor(new Color(255, 255, 255, 100));
            for (int i = 0; i < 35; i++) {
                int x = (i * 137) % windowWidth;
                int y = (i * 83) % 500;
                g.fillOval(x, y, 3, 3);
            }
        }
    }

    public void drawMenuButton(Graphics2D g, BufferedImage image, String text,
                               int x, int y, boolean selected) {
        if (selected) {
            g.setColor(new Color(255, 220, 90, 100));
            g.fillRoundRect(x - 12, y - 10, 175, 85, 18, 18);
        }
        if (image != null) {
            g.drawImage(image, x, y, 150, 65, this);
        } else {
            g.setColor(new Color(50, 80, 130));
            g.fillRoundRect(x, y, 150, 65, 18, 18);
            g.setColor(Color.WHITE);
            g.drawRoundRect(x, y, 150, 65, 18, 18);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString(text, x + 30, y + 40);
        }
    }

    public void drawLevelSelection(Graphics2D g) {
        drawBackground(g);
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRoundRect(250, 180, 700, 560, 30, 30);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 48));
        g.drawString("SELECT LEVEL", 405, 270);

        drawSimpleButton(g, "LEVEL 1", 350, 350, 200, 100);
        drawSimpleButton(g, "LEVEL 2", 650, 350, 200, 100);

        g.setFont(new Font("Arial", Font.PLAIN, 19));
        g.drawString("Choose a level with the mouse or arrow keys.", 350, 510);
        g.drawString("Selected level: " + selectedLevel, 450, 550);
        drawSimpleButton(g, "BACK", 450, 650, 300, 70);
    }

    public void drawGame(Graphics2D g) {
        drawGameBackground(g);
        Graphics2D world = (Graphics2D) g.create();
        world.translate(-cameraX, 0);
        drawPlatforms(world);
        drawCoins(world);
        drawLevelExit(world);
        drawEnemy(world);
        drawPlayer(world);
        drawProjectiles(world);
        drawParticles(world);
        world.dispose();
        drawInterface(g);
    }

    public void drawCoins(Graphics2D g) {
        for (Coin coin : coins) coin.draw(g);
    }

    public void drawLevelExit(Graphics2D g) {
        if (levelExit != null) {
            levelExit.unlocked = exitUnlocked;
            levelExit.draw(g);
        }
    }

    public void drawGameBackground(Graphics2D g) {
        if (gameBackgroundImage != null) {
            g.drawImage(gameBackgroundImage, 0, 0, windowWidth, windowHeight, this);
            return;
        }
        g.setPaint(new java.awt.GradientPaint(0, 0, new Color(115, 190, 235),
            0, windowHeight, new Color(35, 95, 130)));
        g.fillRect(0, 0, windowWidth, windowHeight);
        g.setColor(new Color(255, 255, 255, 120));
        g.fillOval(930, 80, 100, 100);
        g.setColor(new Color(255, 255, 255, 45));
        for (int i = 0; i < 8; i++) {
            int x = i * 180 - 30;
            g.fillOval(x, 560 + (i % 2) * 35, 230, 110);
        }
    }

    public void drawPlatforms(Graphics2D g) {
        for (Platform platform : platforms) platform.draw(g);
    }

    public void drawNPCs(Graphics2D g) {
        for (NPC npc : npcs) npc.draw(g);
    }

    public void drawEnemy(Graphics2D g) {
        if (enemy != null) enemy.draw(g);
    }

    public void drawPlayer(Graphics2D g) {
        if (player != null) player.draw(g);
    }

    public void drawProjectiles(Graphics2D g) {
        for (Projectile projectile : projectiles) projectile.draw(g);
    }

    public void drawParticles(Graphics2D g) {
        for (Particle particle : particles) particle.draw(g);
    }

    public void drawInterface(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(20, 20, 330, 175, 18, 18);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.drawString("Health", 40, 50);
        drawHealthBar(g, 110, 34, 170, 20, player.health, player.maxHealth);
        g.drawString("Potions: " + player.potions, 40, 85);
        g.drawString("Score: " + score, 40, 115);
        g.drawString("Coins: " + coinCount, 190, 85);
        g.drawString("Boss: " + (exitUnlocked ? "defeated" : "ahead"), 190, 115);

        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.drawString("A/D move  W/Space jump  J attack", 40, 145);
        g.drawString("H potion  ESC pause", 40, 170);

        if (bossDialogueOpen) {
            drawBossDialogue(g);
        }

        if (messageTimer > 0) {
            g.setColor(new Color(0, 0, 0, 185));
            g.fillRoundRect(300, 760, 600, 55, 15, 15);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString(message, 330, 795);
        }
    }

    public void drawBossDialogue(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 225));
        g.fillRoundRect(90, 680, 1020, 170, 22, 22);
        g.setColor(new Color(220, 190, 110));
        g.setStroke(new java.awt.BasicStroke(3));
        g.drawRoundRect(90, 680, 1020, 170, 22, 22);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.drawString(bossDialogue[bossDialogueIndex], 125, 745);

        g.setFont(new Font("Arial", Font.PLAIN, 17));
        g.drawString("Нажмите E или ENTER, чтобы продолжить", 690, 820);
    }

    public void drawHealthBar(Graphics2D g, int x, int y, int width,
                              int height, int value, int max) {
        g.setColor(Color.DARK_GRAY);
        g.fillRoundRect(x, y, width, height, 8, 8);

        int current = Math.max(0, Math.min(width, width * value / Math.max(1, max)));

        g.setColor(value > max / 2 ? new Color(60, 210, 90) : new Color(230, 65, 55));
        g.fillRoundRect(x, y, current, height, 8, 8);

        g.setColor(Color.WHITE);
        g.drawRoundRect(x, y, width, height, 8, 8);
    }

    public void drawPause(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, windowWidth, windowHeight);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 55));
        g.drawString("PAUSED", 475, 280);

        drawSimpleButton(g, "CONTINUE", 450, 400, 300, 65);
        drawSimpleButton(g, "MAIN MENU", 450, 490, 300, 65);
        drawSimpleButton(g, "LEVELS", 450, 580, 300, 65);
    }

    public void drawSettings(Graphics2D g) {
        drawBackground(g);

        g.setColor(new Color(0, 0, 0, 175));
        g.fillRoundRect(300, 150, 600, 600, 30, 30);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 48));
        g.drawString("SETTINGS", 455, 240);

        g.setFont(new Font("Arial", Font.PLAIN, 24));
        g.drawString("Volume: " + settingsVolume + " / 10", 420, 360);
        g.drawString("Use LEFT and RIGHT arrows", 420, 405);
        g.drawString("Difficulty: " + difficultyName(), 420, 485);
        g.drawString("Use UP and DOWN arrows", 420, 530);

        drawSimpleButton(g, "BACK", 450, 650, 300, 65);
    }

    public String difficultyName() {
        if (settingsDifficulty == 0) return "Easy";
        if (settingsDifficulty == 1) return "Normal";
        return "Hard";
    }

    public void drawEndScreen(Graphics2D g, boolean won) {
        g.setColor(new Color(10, 15, 35));
        g.fillRect(0, 0, windowWidth, windowHeight);

        g.setColor(won ? new Color(100, 230, 130) : new Color(240, 90, 80));
        g.setFont(new Font("Arial", Font.BOLD, 58));
        g.drawString(won ? "YOU WIN!" : "GAME OVER", 420, 300);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 25));
        g.drawString("Final score: " + score, 490, 390);

        drawSimpleButton(g, "PLAY AGAIN", 450, 550, 300, 70);
        drawSimpleButton(g, "MAIN MENU", 450, 650, 300, 70);
    }

    public void drawSimpleButton(Graphics2D g, String text, int x, int y,
                                 int width, int height) {
        g.setColor(new Color(55, 95, 150));
        g.fillRoundRect(x, y, width, height, 18, 18);
        g.setColor(Color.WHITE);
        g.drawRoundRect(x, y, width, height, 18, 18);
        g.setFont(new Font("Arial", Font.BOLD, 22));
        g.drawString(text, x + 35, y + height / 2 + 8);
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> new Main());
    }
}
