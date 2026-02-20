import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.LinkedList;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener {
    
    // Game constants
    private static final int BOARD_WIDTH = 600;
    private static final int BOARD_HEIGHT = 600;
    private static final int UNIT_SIZE = 25;
    private static final int GAME_UNITS = (BOARD_WIDTH * BOARD_HEIGHT) / UNIT_SIZE;
    private static final int DELAY = 100;
    
    // Snake properties
    private final LinkedList<Point> snake = new LinkedList<>();
    private Direction direction = Direction.RIGHT;
    private Direction nextDirection = Direction.RIGHT;
    
    // Game state
    private Point food;
    private int score = 0;
    private boolean running = false;
    private Timer timer;
    private Random random;
    
    public GamePanel() {
        random = new Random();
        setPreferredSize(new Dimension(BOARD_WIDTH, BOARD_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(new MyKeyAdapter());
        
        startGame();
    }
    
    public void startGame() {
        // Initialize snake with 3 segments
        snake.clear();
        snake.add(new Point(5 * UNIT_SIZE, 10 * UNIT_SIZE));
        snake.add(new Point(4 * UNIT_SIZE, 10 * UNIT_SIZE));
        snake.add(new Point(3 * UNIT_SIZE, 10 * UNIT_SIZE));
        
        direction = Direction.RIGHT;
        nextDirection = Direction.RIGHT;
        score = 0;
        
        generateFood();
        running = true;
        
        if (timer != null) {
            timer.stop();
        }
        
        timer = new Timer(DELAY, this);
        timer.start();
    }
    
    private void generateFood() {
        boolean onSnake;
        do {
            onSnake = false;
            int x = random.nextInt(BOARD_WIDTH / UNIT_SIZE) * UNIT_SIZE;
            int y = random.nextInt(BOARD_HEIGHT / UNIT_SIZE) * UNIT_SIZE;
            food = new Point(x, y);
            
            // Check if food overlaps with snake
            for (Point segment : snake) {
                if (segment.equals(food)) {
                    onSnake = true;
                    break;
                }
            }
        } while (onSnake);
    }
    
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }
    
    private void draw(Graphics g) {
        if (running) {
            // Draw food
            g.setColor(Color.RED);
            g.fillOval(food.x, food.y, UNIT_SIZE, UNIT_SIZE);
            
            // Draw snake
            for (int i = 0; i < snake.size(); i++) {
                Point segment = snake.get(i);
                if (i == 0) {
                    g.setColor(Color.GREEN); // Head color
                } else {
                    g.setColor(new Color(45, 180, 0)); // Body color
                }
                g.fillRect(segment.x, segment.y, UNIT_SIZE, UNIT_SIZE);
                
                // Draw grid (optional)
                g.setColor(Color.DARK_GRAY);
                g.drawRect(segment.x, segment.y, UNIT_SIZE, UNIT_SIZE);
            }
            
            // Draw score
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 16));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("Score: " + score, 
                (BOARD_WIDTH - metrics.stringWidth("Score: " + score)) / 2, 
                g.getFont().getSize());
        } else {
            gameOver(g);
        }
    }
    
    private void move() {
        direction = nextDirection;
        
        // Get current head position
        Point head = new Point(snake.getFirst());
        
        // Move head based on direction
        switch (direction) {
            case UP:
                head.y -= UNIT_SIZE;
                break;
            case DOWN:
                head.y += UNIT_SIZE;
                break;
            case LEFT:
                head.x -= UNIT_SIZE;
                break;
            case RIGHT:
                head.x += UNIT_SIZE;
                break;
        }
        
        // Check for collisions
        checkCollisions(head);
        
        // Add new head
        snake.addFirst(head);
        
        // Check if food eaten
        if (head.equals(food)) {
            score += 10;
            generateFood();
        } else {
            // Remove tail if no food eaten
            snake.removeLast();
        }
    }
    
    private void checkCollisions(Point head) {
        // Check wall collision
        if (head.x < 0 || head.x >= BOARD_WIDTH || 
            head.y < 0 || head.y >= BOARD_HEIGHT) {
            running = false;
            return;
        }
        
        // Check self collision (skip head)
        for (int i = 1; i < snake.size(); i++) {
            if (head.equals(snake.get(i))) {
                running = false;
                return;
            }
        }
    }
    
    private void gameOver(Graphics g) {
        // Score display
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        g.drawString("Score: " + score, 
            (BOARD_WIDTH - metrics1.stringWidth("Score: " + score)) / 2, 
            g.getFont().getSize());
        
        // Game Over text
        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        g.drawString("Game Over", 
            (BOARD_WIDTH - metrics2.stringWidth("Game Over")) / 2, 
            BOARD_HEIGHT / 2);
        
        // Restart instruction
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        FontMetrics metrics3 = getFontMetrics(g.getFont());
        g.drawString("Press SPACE to restart", 
            (BOARD_WIDTH - metrics3.stringWidth("Press SPACE to restart")) / 2, 
            BOARD_HEIGHT / 2 + 50);
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
        }
        repaint();
    }
    
    private class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    if (direction != Direction.RIGHT) {
                        nextDirection = Direction.LEFT;
                    }
                    break;
                case KeyEvent.VK_RIGHT:
                    if (direction != Direction.LEFT) {
                        nextDirection = Direction.RIGHT;
                    }
                    break;
                case KeyEvent.VK_UP:
                    if (direction != Direction.DOWN) {
                        nextDirection = Direction.UP;
                    }
                    break;
                case KeyEvent.VK_DOWN:
                    if (direction != Direction.UP) {
                        nextDirection = Direction.DOWN;
                    }
                    break;
                case KeyEvent.VK_SPACE:
                    if (!running) {
                        startGame();
                    }
                    break;
            }
        }
    }
}