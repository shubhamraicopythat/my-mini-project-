package ludo;

import java.awt.Color;
import java.util.Arrays;

/**
 * Represents a Ludo player.
 * Each player has a specific color and 4 tokens.
 */
public class Player {
    private Color color;
    private String name;
    // Positions of the 4 tokens. 
    // -1 represents "in base".
    // 0-51 represents the main board path.
    // 52-56 represents the home path.
    // 57 represents "finished".
    private int[] tokenPositions;
    private int startingOffset; // The offset on the main board where this player starts (0, 13, 26, 39)

    public Player(Color color, String name, int startingOffset) {
        this.color = color;
        this.name = name;
        this.startingOffset = startingOffset;
        this.tokenPositions = new int[] {-1, -1, -1, -1};
    }

    public Color getColor() {
        return color;
    }

    public String getName() {
        return name;
    }

    public int[] getTokenPositions() {
        return tokenPositions;
    }
    
    public int getStartingOffset() {
        return startingOffset;
    }

    public void setTokenPosition(int tokenIndex, int position) {
        if (tokenIndex >= 0 && tokenIndex < 4) {
            tokenPositions[tokenIndex] = position;
        }
    }
    
    // Check if all tokens have finished (reached 57)
    public boolean hasWon() {
        for (int i = 0; i < 4; i++) {
            if (tokenPositions[i] != 57) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        return "Player{" +
                "name='" + name + '\'' +
                ", color=" + color +
                ", tokenPositions=" + Arrays.toString(tokenPositions) +
                '}';
    }
}
