import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Random;

public class SnakeGame extends JFrame {

    public SnakeGame() {
        initUI();
    }

    private void initUI() {
        add(new GamePanel());
        setResizable(false); // Prevents window resizing issues with borders
        pack(); // Sizes the frame so all contents are at preferred sizes
        
        setTitle("Snake Game");
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            JFrame ex = new SnakeGame();
            ex.setVisible(true);
        });
    }
}

class GamePanel extends JPanel implements ActionListener {

    // Screen and grid configurations
    private final int SCREEN_WIDTH = 600;
    private final int SCREEN_HEIGHT = 600;
    private final int UNIT_SIZE = 25; // Size of game grid units
    private final int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT) / UNIT_SIZE;
    private final int DELAY = 140; // Higher values make the game slower

    // Grid coordinates tracking lists
    private final ArrayList<Integer> xCoordinates = new ArrayList<>();
    private final ArrayList<Integer> yCoordinates = new ArrayList<>();
    
    private int bodyParts = 3; // Starting snake body segments
    private int applesEaten;
    private int appleX;
    private int appleY;
    
    // Direction tracking: 'U' (Up), 'D' (Down), 'L' (Left), 'R' (Right)
    private char direction = 'R'; 
    private boolean running = false;
    private Timer timer;
    private Random random;

    public GamePanel() {
        random = new Random();
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.black);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        startGame();
    }

    public void startGame() {
        // Reset game state elements
        xCoordinates.clear();
        yCoordinates.clear();
        bodyParts = 3;
        applesEaten = 0;
        direction = 'R';
        
        // Spawn snake at the top left area
        for (int i = 0; i < bodyParts; i++) {
            xCoordinates.add(100 - (i * UNIT_SIZE));
            yCoordinates.add(100);
        }

        newApple();
        running = true;
        
        if (timer != null) {
            timer.stop();
        }
        timer = new Timer(DELAY, this);
        timer.start();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        if (running) {
            // Draw apple grid item
            g.setColor(Color.red);
            g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);

            // Draw snake parts
            for (int i = 0; i < bodyParts; i++) {
                if (i == 0) {
                    g.setColor(Color.green); // Head
                    g.fillRect(xCoordinates.get(i), yCoordinates.get(i), UNIT_SIZE, UNIT_SIZE);
                } else {
                    g.setColor(new Color(45, 180, 0)); // Body
                    g.fillRect(xCoordinates.get(i), yCoordinates.get(i), UNIT_SIZE, UNIT_SIZE);
                }
            }
            
            // Draw current real-time UI score
            g.setColor(Color.white);
            g.setFont(new Font("Ink Free", Font.BOLD, 30));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("Score: " + applesEaten, (SCREEN_WIDTH - metrics.stringWidth("Score: " + applesEaten)) / 2, g.getFont().getSize());
        } else {
            gameOver(g);
        }
    }

    public void newApple() {
        // Find a random layout grid slot for the apple
        appleX = random.nextInt((int) (SCREEN_WIDTH / UNIT_SIZE)) * UNIT_SIZE;
        appleY = random.nextInt((int) (SCREEN_HEIGHT / UNIT_SIZE)) * UNIT_SIZE;
    }

    public void move() {
        // Move the body coordinates forward sequentially up the chain
        for (int i = bodyParts - 1; i > 0; i--) {
            xCoordinates.set(i, xCoordinates.get(i - 1));
            yCoordinates.set(i, yCoordinates.get(i - 1));
        }

        // Shift head position relative to the current direction
        switch (direction) {
            case 'U':
                yCoordinates.set(0, yCoordinates.get(0) - UNIT_SIZE);
                break;
            case 'D':
                yCoordinates.set(0, yCoordinates.get(0) + UNIT_SIZE);
                break;
            case 'L':
                xCoordinates.set(0, xCoordinates.get(0) - UNIT_SIZE);
                break;
            case 'R':
                xCoordinates.set(0, xCoordinates.get(0) + UNIT_SIZE);
                break;
        }
    }

    public void checkApple() {
        // Verify if head position overlaps with the apple item grid
        if ((xCoordinates.get(0) == appleX) && (yCoordinates.get(0) == appleY)) {
            bodyParts++;
            applesEaten++;
            
            // Add a temporary trailing body coordinate space placeholder
            xCoordinates.add(xCoordinates.get(xCoordinates.size() - 1));
            yCoordinates.add(yCoordinates.get(yCoordinates.size() - 1));
            
            newApple();
        }
    }

    public void checkCollisions() {
        // Verify if the snake head collides with any part of its body
        for (int i = bodyParts - 1; i > 0; i--) {
            if ((xCoordinates.get(0).equals(xCoordinates.get(i))) && (yCoordinates.get(0).equals(yCoordinates.get(i)))) {
                running = false;
                break;
            }
        }
        
        // Verify wall boundary collisions
        if (xCoordinates.get(0) < 0 || xCoordinates.get(0) >= SCREEN_WIDTH ||
            yCoordinates.get(0) < 0 || yCoordinates.get(0) >= SCREEN_HEIGHT) {
            running = false;
        }

        if (!running) {
            timer.stop();
        }
    }

    public void gameOver(Graphics g) {
        // Display final score details
        g.setColor(Color.white);
        g.setFont(new Font("Ink Free", Font.BOLD, 35));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        g.drawString("Final Score: " + applesEaten, (SCREEN_WIDTH - metrics1.stringWidth("Final Score: " + applesEaten)) / 2, SCREEN_HEIGHT / 3);

        // Display basic Game Over title layout text
        g.setColor(Color.red);
        g.setFont(new Font("Ink Free", Font.BOLD, 75));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        g.drawString("Game Over", (SCREEN_WIDTH - metrics2.stringWidth("Game Over")) / 2, SCREEN_HEIGHT / 2);
        
        // Instructions hint text string
        g.setColor(Color.gray);
        g.setFont(new Font("Ink Free", Font.BOLD, 25));
        FontMetrics metrics3 = getFontMetrics(g.getFont());
        g.drawString("Press SPACEBAR to Restart", (SCREEN_WIDTH - metrics3.stringWidth("Press SPACEBAR to Restart")) / 2, (int)(SCREEN_HEIGHT * 0.7));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }

    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    if (direction != 'R') direction = 'L'; // Lock 180 degree turns
                    break;
                case KeyEvent.VK_RIGHT:
                    if (direction != 'L') direction = 'R';
                    break;
                case KeyEvent.VK_UP:
                    if (direction != 'D') direction = 'U';
                    break;
                case KeyEvent.VK_DOWN:
                    if (direction != 'U') direction = 'D';
                    break;
                case KeyEvent.VK_SPACE:
                    if (!running) startGame(); // Restart trigger
                    break;
            }
        }
    }
}
