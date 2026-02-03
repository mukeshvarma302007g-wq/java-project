import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;

public class SkateboardSliderGame extends JFrame {
    public SkateboardSliderGame() {
        setTitle("Skateboard Slider - River Adventure");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        add(new GamePanel());
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SkateboardSliderGame());
    }
}

class GamePanel extends JPanel {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int FPS = 60;

    private Player player;
    private ArrayList<Obstacle> obstacles;
    private ArrayList<Coin> coins;
    private int score = 0;
    private int health = 3;
    private boolean gameOver = false;
    private boolean paused = false;
    private int level = 1;

    private Random random;
    private long lastObstacleTime = 0;
    private long obstacleSpawnRate = 1500; // milliseconds

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(135, 206, 235)); // Sky blue

        player = new Player(WIDTH / 2, HEIGHT - 80);
        obstacles = new ArrayList<>();
        coins = new ArrayList<>();
        random = new Random();

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                    player.moveLeft();
                } else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    player.moveRight();
                } else if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    paused = !paused;
                } else if (e.getKeyCode() == KeyEvent.VK_R && gameOver) {
                    restartGame();
                }
            }
        });

        setFocusable(true);

        javax.swing.Timer gameTimer = new javax.swing.Timer(1000 / FPS, e -> {
            if (!gameOver && !paused) {
                update();
            }
            repaint();
        });
        gameTimer.start();
    }

    private void update() {
        // Update player
        player.update(WIDTH);

        // Spawn obstacles
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastObstacleTime > obstacleSpawnRate) {
            spawnObstacle();
            lastObstacleTime = currentTime;
        }

        // Spawn coins occasionally
        if (random.nextInt(100) < 2) {
            coins.add(new Coin(random.nextInt(WIDTH - 40), -30));
        }

        // Update obstacles
        for (int i = obstacles.size() - 1; i >= 0; i--) {
            Obstacle obs = obstacles.get(i);
            obs.update();

            // Check collision with player
            if (obs.collidesWith(player)) {
                health--;
                obstacles.remove(i);
                if (health <= 0) {
                    gameOver = true;
                }
            } else if (obs.getY() > HEIGHT) {
                score += 10;
                obstacles.remove(i);
            }
        }

        // Update coins
        for (int i = coins.size() - 1; i >= 0; i--) {
            Coin coin = coins.get(i);
            coin.update();

            if (coin.collidesWith(player)) {
                score += 50;
                coins.remove(i);
            } else if (coin.getY() > HEIGHT) {
                coins.remove(i);
            }
        }

        // Increase difficulty
        if (score > 0 && score % 500 == 0) {
            level = (score / 500) + 1;
            obstacleSpawnRate = Math.max(800, 1500 - (level * 100));
        }
    }

    private void spawnObstacle() {
        int type = random.nextInt(3);
        int x = random.nextInt(WIDTH - 40);
        obstacles.add(new Obstacle(x, -30, type));
    }

    private void restartGame() {
        player = new Player(WIDTH / 2, HEIGHT - 80);
        obstacles.clear();
        coins.clear();
        score = 0;
        health = 3;
        gameOver = false;
        level = 1;
        obstacleSpawnRate = 1500;
        lastObstacleTime = System.currentTimeMillis();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw river
        drawRiver(g2d);

        // Draw player
        player.draw(g2d);

        // Draw obstacles
        for (Obstacle obs : obstacles) {
            obs.draw(g2d);
        }

        // Draw coins
        for (Coin coin : coins) {
            coin.draw(g2d);
        }

        // Draw HUD
        drawHUD(g2d);

        // Draw pause screen
        if (paused) {
            drawPauseScreen(g2d);
        }

        // Draw game over screen
        if (gameOver) {
            drawGameOverScreen(g2d);
        }
    }

    private void drawRiver(Graphics2D g2d) {
        // Water
        g2d.setColor(new Color(30, 144, 255));
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        // Wave effect with moving lines
        g2d.setColor(new Color(65, 180, 255));
        g2d.setStroke(new BasicStroke(2));
        for (int i = 0; i < HEIGHT; i += 20) {
            g2d.drawLine(0, i, WIDTH, i);
        }
    }

    private void drawHUD(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 20));

        // Score
        g2d.drawString("Score: " + score, 20, 30);

        // Health
        g2d.setColor(Color.RED);
        g2d.drawString("Health: " + health, WIDTH - 150, 30);

        // Level
        g2d.setColor(Color.BLACK);
        g2d.drawString("Level: " + level, WIDTH / 2 - 30, 30);

        // Instructions
        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        g2d.drawString("← → to move | SPACE to pause", 20, HEIGHT - 10);
    }

    private void drawPauseScreen(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 48));
        String pauseText = "PAUSED";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (WIDTH - fm.stringWidth(pauseText)) / 2;
        g2d.drawString(pauseText, x, HEIGHT / 2);

        g2d.setFont(new Font("Arial", Font.PLAIN, 20));
        String resumeText = "Press SPACE to resume";
        fm = g2d.getFontMetrics();
        x = (WIDTH - fm.stringWidth(resumeText)) / 2;
        g2d.drawString(resumeText, x, HEIGHT / 2 + 50);
    }

    private void drawGameOverScreen(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 200));
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        g2d.setColor(Color.RED);
        g2d.setFont(new Font("Arial", Font.BOLD, 56));
        String gameOverText = "GAME OVER!";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (WIDTH - fm.stringWidth(gameOverText)) / 2;
        g2d.drawString(gameOverText, x, HEIGHT / 2 - 50);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.PLAIN, 24));
        String scoreText = "Final Score: " + score;
        fm = g2d.getFontMetrics();
        x = (WIDTH - fm.stringWidth(scoreText)) / 2;
        g2d.drawString(scoreText, x, HEIGHT / 2 + 20);

        g2d.setFont(new Font("Arial", Font.PLAIN, 20));
        String restartText = "Press R to restart";
        fm = g2d.getFontMetrics();
        x = (WIDTH - fm.stringWidth(restartText)) / 2;
        g2d.drawString(restartText, x, HEIGHT / 2 + 80);
    }
}

class Player {
    private int x, y;
    private int width = 40;
    private int height = 50;
    private int speed = 5;
    private int boardY;

    public Player(int x, int y) {
        this.x = x;
        this.y = y;
        this.boardY = y + height - 10;
    }

    public void moveLeft() {
        if (x > 0) {
            x -= speed;
        }
    }

    public void moveRight() {
        if (x < 800 - width) {
            x += speed;
        }
    }

    public void update(int panelWidth) {
        // Keep player in bounds
        if (x < 0)
            x = 0;
        if (x > panelWidth - width)
            x = panelWidth - width;
        boardY = y + height - 10;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public void draw(Graphics2D g2d) {
        // Draw player body (stick figure on skateboard)
        g2d.setColor(new Color(200, 100, 50)); // Brown

        // Head
        g2d.fillOval(x + 15, y, 10, 10);

        // Body
        g2d.setStroke(new BasicStroke(2));
        g2d.setColor(Color.BLACK);
        g2d.drawLine(x + 20, y + 10, x + 20, y + 25);

        // Arms
        g2d.drawLine(x + 20, y + 15, x + 10, y + 12);
        g2d.drawLine(x + 20, y + 15, x + 30, y + 12);

        // Legs
        g2d.drawLine(x + 20, y + 25, x + 15, y + 40);
        g2d.drawLine(x + 20, y + 25, x + 25, y + 40);

        // Skateboard
        g2d.setColor(new Color(255, 100, 0)); // Orange skateboard
        g2d.fillRoundRect(x + 5, boardY, width - 10, 12, 5, 5);

        // Skateboard wheels
        g2d.setColor(Color.BLACK);
        g2d.fillOval(x + 10, boardY + 10, 6, 6);
        g2d.fillOval(x + width - 16, boardY + 10, 6, 6);
    }
}

class Obstacle {
    private int x, y;
    private int width = 40;
    private int height = 40;
    private int speed = 3;
    private int type; // 0 = rock, 1 = log, 2 = whirlpool

    public Obstacle(int x, int y, int type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    public void update() {
        y += speed;
    }

    public int getY() {
        return y;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public boolean collidesWith(Player player) {
        return getBounds().intersects(player.getBounds());
    }

    public void draw(Graphics2D g2d) {
        if (type == 0) {
            drawRock(g2d);
        } else if (type == 1) {
            drawLog(g2d);
        } else {
            drawWhirlpool(g2d);
        }
    }

    private void drawRock(Graphics2D g2d) {
        g2d.setColor(Color.GRAY);
        g2d.fillPolygon(
                new int[] { x, x + width, x + width, x },
                new int[] { y + 10, y, y + height, y + height - 10 },
                4);
        g2d.setColor(Color.BLACK);
        g2d.drawPolygon(
                new int[] { x, x + width, x + width, x },
                new int[] { y + 10, y, y + height, y + height - 10 },
                4);
    }

    private void drawLog(Graphics2D g2d) {
        g2d.setColor(new Color(139, 69, 19)); // Saddle brown
        g2d.fillRoundRect(x, y + 10, width, 20, 10, 10);
        g2d.setColor(Color.BLACK);
        g2d.drawRoundRect(x, y + 10, width, 20, 10, 10);
    }

    private void drawWhirlpool(Graphics2D g2d) {
        g2d.setColor(new Color(255, 200, 0)); // Yellow whirlpool
        g2d.fillOval(x, y, width, height);
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(x, y, width, height);
        g2d.drawOval(x + 5, y + 5, width - 10, height - 10);
    }
}

class Coin {
    private int x, y;
    private int radius = 15;
    private int speed = 2;
    private double rotation = 0;

    public Coin(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void update() {
        y += speed;
        rotation += 0.1;
    }

    public int getY() {
        return y;
    }

    public Rectangle getBounds() {
        return new Rectangle(x - radius, y - radius, radius * 2, radius * 2);
    }

    public boolean collidesWith(Player player) {
        return getBounds().intersects(player.getBounds());
    }

    public void draw(Graphics2D g2d) {
        g2d.setColor(Color.YELLOW);
        g2d.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        g2d.setColor(Color.ORANGE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(x - radius, y - radius, radius * 2, radius * 2);

        // Draw coin shine
        g2d.setColor(new Color(255, 255, 100, 100));
        g2d.fillOval(x - radius / 2, y - radius / 2, radius, radius);
    }
}
