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
    }
}