import javax.swing.*;

public class SnakeGame extends JFrame {
    
    public SnakeGame() {
        initUI();
    }
    
    private void initUI() {
        add(new GamePanel());
        
        setTitle("Snake Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new SnakeGame();
            frame.setVisible(true);
        });
    }
}