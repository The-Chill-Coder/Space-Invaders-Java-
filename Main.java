import javax.swing.*;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) throws Exception {
        UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        //window variables
        int tileSize = 32;
        int rows = 16;
        int columns = 16;
        int boardWidth = tileSize * columns;// 32*16 = 512px
        int boardHeight = tileSize * rows;// 32*16 = 512px

        JFrame frame = new JFrame("Space Invaders");
        Space_Invaders gamePanel = new Space_Invaders();
        frame.add(gamePanel);
        frame.pack();
        frame.setSize(boardWidth, boardHeight);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
        gamePanel.requestFocusInWindow();


    }
}