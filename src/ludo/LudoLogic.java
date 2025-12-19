package ludo;

import java.awt.Color;
import java.util.Random;

/**
 * Manages the logic of the Ludo game.
 * Handles dice rolls, moves, and win conditions.
 */
public class LudoLogic {
    public static final int TOTAL_STEPS_MAIN_BOARD = 52;
    public static final int START_OFFSET_RED = 0;
    public static final int START_OFFSET_GREEN = 13;
    public static final int START_OFFSET_YELLOW = 26;
    public static final int START_OFFSET_BLUE = 39;
    
    private Player[] players;
    private int currentPlayerIndex;
    private int currentDiceValue;
    private boolean isDiceRolled;
    private Random random;

    public LudoLogic() {
        players = new Player[4];
        players[0] = new Player(Color.RED, "Red", START_OFFSET_RED);
        players[1] = new Player(Color.GREEN, "Green", START_OFFSET_GREEN);
        players[2] = new Player(Color.YELLOW, "Yellow", START_OFFSET_YELLOW);
        players[3] = new Player(Color.BLUE, "Blue", START_OFFSET_BLUE);
        
        currentPlayerIndex = 0; // Red starts
        currentDiceValue = 0;
        isDiceRolled = false;
        random = new Random();
    }
    
    public Player getCurrentPlayer() {
        return players[currentPlayerIndex];
    }
    
    public Player[] getPlayers() {
        return players;
    }

    public int getDiceValue() {
        return currentDiceValue;
    }
    
    public boolean isDiceRolled() {
        return isDiceRolled;
    }

    // Roll the dice (1-6)
    public int rollDice() {
        if (isDiceRolled) return currentDiceValue; // Already rolled for this turn
        
        currentDiceValue = random.nextInt(6) + 1;
        isDiceRolled = true;
        
        // If no moves are possible with this roll, wait a bit then check/pass turn
        // (UI will handle the "wait", logic just provides the state)
        
        return currentDiceValue;
    }
    
    // Move a specific token for the current player
    // Returns true if move was successful
    public boolean moveToken(int tokenIndex) {
        if (!isDiceRolled) return false;
        
        Player player = players[currentPlayerIndex];
        int currentPos = player.getTokenPositions()[tokenIndex];
        
        // Logic for opening a token
        if (currentPos == -1) {
            if (currentDiceValue == 6) {
                player.setTokenPosition(tokenIndex, 0); // 0 is the start of the path relative to player
                // Rolling a 6 usually gives another turn, but for simplicity let's stick to basic alternating
                // Or maybe implement the extra turn rule.
                
                // Let's check for kills
                handleKill(player, 0); // 0 relative check
                
                isDiceRolled = false; // Turn consumed
                // if not 6, let's say turn passes? Or if 6, repeat turn?
                // Standard rule: 6 gets another roll.
                if (currentDiceValue != 6) { 
                    nextTurn(); 
                } else {
                     isDiceRolled = false; // Allow another roll
                }
                return true;
            } else {
                return false; // Cannot move this token
            }
        }
        
        // Logic for moving on board
        if (currentPos >= 0 && currentPos < 57) {
            int newPos = currentPos + currentDiceValue;
            
            if (newPos > 57) {
                return false; // Cannot overshoot the end
            }
            
            player.setTokenPosition(tokenIndex, newPos);
            
            // Handle Kills (only if on main board)
            if (newPos < 52) {
                handleKill(player, newPos);
            }
            
            isDiceRolled = false;
            
            if (currentDiceValue != 6) {
                nextTurn();
            } else {
                 isDiceRolled = false; // Allow another roll
            }
            return true;
        }
        
        return false;
    }
    
    // Check if any move is possible for the current player
    public boolean hasValidMove() {
       Player p = players[currentPlayerIndex];
       for (int pos : p.getTokenPositions()) {
           if (pos == -1 && currentDiceValue == 6) return true;
           if (pos != -1 && pos + currentDiceValue <= 57) return true;
       }
       return false;
    }

    public void nextTurn() {
        currentPlayerIndex = (currentPlayerIndex + 1) % 4;
        isDiceRolled = false;
        currentDiceValue = 0;
    }

    // Check if the current player's token at relativePos lands on an opponent
    private void handleKill(Player currentPlayer, int relativePos) {
        // Convert relativePos to global position (0-51)
        if (relativePos >= 51) return; // Safe zone/Home path - no kills
        // Note: Global board is circular 0-51.
        
        int globalPos = (relativePos + currentPlayer.getStartingOffset()) % 52;
        
        // Safe spots (Stars) usuall at 0, 8, 13, 21, 26, 34, 39, 47 (relative to board start 0? or relative to player?)
        // Standard board has safe spots where players start.
        // And usually 8 steps ahead.
        // Let's skip safe spot implementation for MVP if complexity is high, but "Good Looking" implies feature complete.
        // Let's implement basic kill first.
        
        for (Player p : players) {
            if (p == currentPlayer) continue;
            
            int[] tokens = p.getTokenPositions();
            for (int i = 0; i < 4; i++) {
                int pPos = tokens[i];
                if (pPos != -1 && pPos < 52) { // Determine if opponent is ON the board
                    int pGlobal = (pPos + p.getStartingOffset()) % 52;
                    if (pGlobal == globalPos) {
                        // KILL!
                        // Send opponent back to base
                        p.setTokenPosition(i, -1);
                        // Rule: Killing usually gives another turn.
                        // We'll skip that complexity for now to keep turns simple, or set flag.
                    }
                }
            }
        }
    }
}
