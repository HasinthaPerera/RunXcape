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
class GamePanel extends JPanel implements ActionListener,KeyListener {
    private final int GROUND_Y=300;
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

    private int score = 0;
    private int highScore = 0;
    private String difficulty = "Easy";


}