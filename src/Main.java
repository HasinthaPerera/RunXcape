import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import java.io.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(GameFrame::new);
    }
}

class GameFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel container;
    private GamePanel gamePanel;

    public GameFrame() {
        setTitle("Temple Run 2D");
        setSize(800, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);

        // Background image menu
        BackgroundPanel difficultyPanel = new BackgroundPanel("/background.jpg");
        difficultyPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        String[] difficulties = {"Easy", "Normal", "Hard"};
        for (String difficulty : difficulties) {
            JButton button = new JButton(difficulty);
            button.setFont(new Font("Arial", Font.BOLD, 24));
            button.setFocusable(false);
            button.addActionListener(e -> {
                gamePanel.setDifficulty(difficulty);
                cardLayout.show(container, "game");
                gamePanel.requestFocusInWindow();
                gamePanel.startGame();
            });
            difficultyPanel.add(button, gbc);
        }

        gamePanel = new GamePanel(() -> cardLayout.show(container, "menu"));

        container.add(difficultyPanel, "menu");
        container.add(gamePanel, "game");

        add(container);
        setVisible(true);
    }
}

class BackgroundPanel extends JPanel {
    private Image backgroundImage;

    public BackgroundPanel(String path) {
        try {
            backgroundImage = new ImageIcon(getClass().getResource(path)).getImage();
        } catch (Exception e) {
            System.err.println("Background image not found: " + path);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}

class GamePanel extends JPanel implements ActionListener, KeyListener {
    private final int GROUND_Y = 300;
    private final int PLAYER_WIDTH = 30;
    private final int PLAYER_HEIGHT = 50;
    private final int[] laneX = {200, 300, 400};

    private Rectangle player;
    private ArrayList<Rectangle> obstacles = new ArrayList<>();
    private ArrayList<Rectangle> coins = new ArrayList<>();
    private Random rand = new Random();

    private Timer timer;
    private int velocityY = 0;
    private boolean jumping = false;
    private boolean gameOver = false;
    private int currentLane;

    private int score = 0;
    private int highScore = 0;
    private String difficulty = "Easy";

    private Runnable onReturnToMenu;
    private int obstacleSpeed = 5;
    private int jumpStrength = -15;

    private Image backgroundImage;

    public GamePanel(Runnable onReturnToMenu) {
        this.onReturnToMenu = onReturnToMenu;
        setFocusable(true);
        addKeyListener(this);
        try {
            backgroundImage = new ImageIcon(getClass().getResource("/game background.jpg")).getImage();
        } catch (Exception e) {
            System.err.println("Could not load game background image");
        }
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
        switch (difficulty.toLowerCase()) {
            case "easy":
                obstacleSpeed = 4;
                jumpStrength = -18;
                break;
            case "normal":
                obstacleSpeed = 10;
                jumpStrength = -16;
                break;
            case "hard":
                obstacleSpeed = 20;
                jumpStrength = -15;
                break;
        }
        loadHighScore();
    }

    public void startGame() {
        obstacles.clear();
        coins.clear();
        currentLane = 1;
        player = new Rectangle(laneX[currentLane], GROUND_Y - PLAYER_HEIGHT, PLAYER_WIDTH, PLAYER_HEIGHT);
        velocityY = 0;
        jumping = false;
        gameOver = false;
        score = 0;

        obstacles.add(generateObstacle());
        coins.add(generateCoin());

        if (timer != null) timer.stop();
        timer = new Timer(15, this);
        timer.start();
    }

    private void loadHighScore() {
        String file = "highscore_" + difficulty.toLowerCase() + ".dat";
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            highScore = Integer.parseInt(reader.readLine());
        } catch (Exception e) {
            highScore = 0;
        }
    }

    private void saveHighScore() {
        String file = "highscore_" + difficulty.toLowerCase() + ".dat";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(String.valueOf(highScore));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Rectangle generateObstacle() {
        int lane = rand.nextInt(3);
        return new Rectangle(laneX[lane] + 400, GROUND_Y - 40, 30, 40);
    }

    private Rectangle generateCoin() {
        int lane = rand.nextInt(3);
        return new Rectangle(laneX[lane] + 405, GROUND_Y - 100, 20, 20);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            setBackground(Color.CYAN);
        }

        g.setColor(new Color(7, 83, 5));
        g.fillRect(0, GROUND_Y, getWidth(), 100);

        g.setColor(Color.RED);
        g.fillRect(player.x, player.y, player.width, player.height);

        g.setColor(Color.white);
        for (Rectangle obs : obstacles) {
            g.fillRect(obs.x, obs.y, obs.width, obs.height);
        }

        g.setColor(Color.orange);
        for (Rectangle coin : coins) {
            g.fillOval(coin.x, coin.y, coin.width, coin.height);
        }

        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + score, 10, 30);
        g.drawString("High Score (" + difficulty + "): " + highScore, 10, 60);

        if (gameOver) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 36));
            g.drawString("GAME OVER", 300, 150);
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Press R to Restart or M for Menu", 250, 190);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameOver) return;

        velocityY += 1;
        player.y += velocityY;

        if (player.y >= GROUND_Y - PLAYER_HEIGHT) {
            player.y = GROUND_Y - PLAYER_HEIGHT;
            velocityY = 0;
            jumping = false;
        }

        ArrayList<Rectangle> toRemoveObs = new ArrayList<>();
        ArrayList<Rectangle> toAddObs = new ArrayList<>();

        for (Rectangle obs : new ArrayList<>(obstacles)) {
            obs.x -= obstacleSpeed;

            if (obs.x + obs.width < 0) {
                toRemoveObs.add(obs);
                toAddObs.add(generateObstacle());
            }

            if (player.intersects(obs) && player.y + player.height >= obs.y) {
                gameOver = true;
                timer.stop();
                if (score > highScore) {
                    highScore = score;
                    saveHighScore();
                }
            }
        }

        obstacles.removeAll(toRemoveObs);
        obstacles.addAll(toAddObs);

        ArrayList<Rectangle> toRemoveCoins = new ArrayList<>();
        ArrayList<Rectangle> toAddCoins = new ArrayList<>();

        for (Rectangle coin : new ArrayList<>(coins)) {
            coin.x -= obstacleSpeed;

            if (coin.x + coin.width < 0) {
                toRemoveCoins.add(coin);
                toAddCoins.add(generateCoin());
            }

            if (player.intersects(coin)) {
                toRemoveCoins.add(coin);
                score += 50;
                toAddCoins.add(generateCoin());
            }
        }

        coins.removeAll(toRemoveCoins);
        coins.addAll(toAddCoins);

        score++;
        repaint();
    }

    @Override public void keyPressed(KeyEvent e) {
        if (gameOver) {
            if (e.getKeyCode() == KeyEvent.VK_R) {
                startGame();
            } else if (e.getKeyCode() == KeyEvent.VK_M) {
                if (timer != null) timer.stop();
                onReturnToMenu.run();
            }
        } else {
            if (e.getKeyCode() == KeyEvent.VK_SPACE && !jumping) {
                jumping = true;
                velocityY = jumpStrength;
            }
            if (e.getKeyCode() == KeyEvent.VK_LEFT && currentLane > 0) {
                currentLane--;
                player.x = laneX[currentLane];
            }
            if (e.getKeyCode() == KeyEvent.VK_RIGHT && currentLane < 2) {
                currentLane++;
                player.x = laneX[currentLane];
            }
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}
}