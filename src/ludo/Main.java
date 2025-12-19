package ludo;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Ludo Game Project");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            LudoLogic logic = new LudoLogic();
            GamePanel panel = new GamePanel(logic);

            frame.add(panel);
            frame.pack();
            frame.setLocationRelativeTo(null); // Center on screen
            frame.setVisible(true);
        });
    }
}
