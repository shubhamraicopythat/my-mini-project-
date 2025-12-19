# Ludo Game Project - Source Code

This document contains the full source code for the Ludo Game project.

## 1. Main.java
Entry point of the application.

```java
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
```

## 2. LudoLogic.java
Handles the game rules, dice rolling, and move validation.

```java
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

    public int rollDice() {
        if (isDiceRolled) return currentDiceValue; 
        
        currentDiceValue = random.nextInt(6) + 1;
        isDiceRolled = true;
        
        return currentDiceValue;
    }
    
    public boolean moveToken(int tokenIndex) {
        if (!isDiceRolled) return false;
        
        Player player = players[currentPlayerIndex];
        int currentPos = player.getTokenPositions()[tokenIndex];
        
        // Logic for opening a token
        if (currentPos == -1) {
            if (currentDiceValue == 6) {
                player.setTokenPosition(tokenIndex, 0); 
                handleKill(player, 0); 
                
                isDiceRolled = false; 
                if (currentDiceValue != 6) { 
                    nextTurn(); 
                } else {
                     isDiceRolled = false; 
                }
                return true;
            } else {
                return false; 
            }
        }
        
        // Logic for moving on board
        if (currentPos >= 0 && currentPos < 57) {
            int newPos = currentPos + currentDiceValue;
            
            if (newPos > 57) {
                return false; 
            }
            
            player.setTokenPosition(tokenIndex, newPos);
            
            if (newPos < 52) {
                handleKill(player, newPos);
            }
            
            isDiceRolled = false;
            
            if (currentDiceValue != 6) {
                nextTurn();
            } else {
                 isDiceRolled = false; 
            }
            return true;
        }
        
        return false;
    }
    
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

    private void handleKill(Player currentPlayer, int relativePos) {
        if (relativePos >= 51) return; 
        
        int globalPos = (relativePos + currentPlayer.getStartingOffset()) % 52;
        
        for (Player p : players) {
            if (p == currentPlayer) continue;
            
            int[] tokens = p.getTokenPositions();
            for (int i = 0; i < 4; i++) {
                int pPos = tokens[i];
                if (pPos != -1 && pPos < 52) { 
                    int pGlobal = (pPos + p.getStartingOffset()) % 52;
                    if (pGlobal == globalPos) {
                        p.setTokenPosition(i, -1);
                    }
                }
            }
        }
    }
}
```

## 3. Player.java
Represents a player and their tokens.

```java
package ludo;

import java.awt.Color;
import java.util.Arrays;

public class Player {
    private Color color;
    private String name;
    private int[] tokenPositions;
    private int startingOffset; 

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
```

## 4. GamePanel.java
The GUI component that draws all graphics.

```java
package ludo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GamePanel extends JPanel {
    private LudoLogic logic;
    private int unitSize = 40; 
    private int boardSize = 15; 

    public GamePanel(LudoLogic logic) {
        this.logic = logic;
        this.setPreferredSize(new Dimension(800, 700));
        this.setBackground(Color.WHITE);
        
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });
    }

    private void handleMouseClick(int x, int y) {
        int boardWidth = 15 * unitSize;
        
        if (x > boardWidth && x < boardWidth + 150 && y > 100 && y < 150) {
            if (!logic.isDiceRolled()) {
                int roll = logic.rollDice();
                repaint();
                
                if (!logic.hasValidMove()) {
                   Timer t = new Timer(1000, evt -> {
                       logic.nextTurn();
                       repaint();
                   });
                   t.setRepeats(false);
                   t.start();
                }
            }
        } else {
            Player currentPlayer = logic.getCurrentPlayer();
            for (int i = 0; i < 4; i++) {
                int pos = currentPlayer.getTokenPositions()[i];
                Point p = getTokenCoordinates(currentPlayer, i, pos);
                if (p != null) {
                    double dist = Math.sqrt(Math.pow(x - p.x, 2) + Math.pow(y - p.y, 2));
                    if (dist < unitSize / 2) {
                        if (logic.moveToken(i)) {
                            repaint();
                            return;
                        }
                    }
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawBoard(g2);
        drawTokens(g2);
        drawInfoPanel(g2);
    }

    private void drawBoard(Graphics2D g2) {
        int startX = 20;
        int startY = 20;

        drawBox(g2, startX, startY, Color.RED); 
        drawBox(g2, startX + 9 * unitSize, startY, Color.GREEN); 
        drawBox(g2, startX + 9 * unitSize, startY + 9 * unitSize, Color.YELLOW); 
        drawBox(g2, startX, startY + 9 * unitSize, Color.BLUE); 

        g2.setColor(Color.WHITE);
        g2.fillRect(startX + 6 * unitSize, startY, 3 * unitSize, 6 * unitSize); 
        g2.fillRect(startX + 6 * unitSize, startY + 9 * unitSize, 3 * unitSize, 6 * unitSize); 
        g2.fillRect(startX, startY + 6 * unitSize, 6 * unitSize, 3 * unitSize); 
        g2.fillRect(startX + 9 * unitSize, startY + 6 * unitSize, 6 * unitSize, 3 * unitSize); 
        
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1));
        
        for(int i=0; i<3; i++) {
            for(int j=0; j<6; j++) {
                g2.drawRect(startX + (6+i)*unitSize, startY + j*unitSize, unitSize, unitSize); 
                g2.drawRect(startX + (6+i)*unitSize, startY + (9+j)*unitSize, unitSize, unitSize); 
            }
        }
        for(int i=0; i<6; i++) {
             for(int j=0; j<3; j++) {
                 g2.drawRect(startX + i*unitSize, startY + (6+j)*unitSize, unitSize, unitSize); 
                 g2.drawRect(startX + (9+i)*unitSize, startY + (6+j)*unitSize, unitSize, unitSize); 
             }
        }
        
        g2.setColor(Color.GREEN);
        for(int j=1; j<6; j++) g2.fillRect(startX + 7*unitSize, startY + j*unitSize, unitSize, unitSize);
        
        g2.setColor(Color.BLUE);
        for(int j=9; j<14; j++) g2.fillRect(startX + 7*unitSize, startY + j*unitSize, unitSize, unitSize);
        
        g2.setColor(Color.RED);
        for(int i=1; i<6; i++) g2.fillRect(startX + i*unitSize, startY + 7*unitSize, unitSize, unitSize);

        g2.setColor(Color.YELLOW);
        for(int i=9; i<14; i++) g2.fillRect(startX + i*unitSize, startY + 7*unitSize, unitSize, unitSize);
        
        g2.setColor(Color.CYAN); 
        g2.fillRect(startX + 6*unitSize, startY + 6*unitSize, 3*unitSize, 3*unitSize);
        g2.setColor(Color.GREEN);
        g2.fillPolygon(new int[]{startX+6*unitSize, startX+9*unitSize, startX+7*unitSize+unitSize/2}, 
                       new int[]{startX+6*unitSize, startX+6*unitSize, startX+7*unitSize+unitSize/2}, 3);
                       
        g2.setColor(Color.BLACK);
    }

    private void drawBox(Graphics2D g2, int x, int y, Color c) {
        g2.setColor(c);
        g2.fillRect(x, y, 6 * unitSize, 6 * unitSize);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(3));
        g2.drawRect(x, y, 6 * unitSize, 6 * unitSize);
        
        g2.setColor(Color.WHITE);
        g2.fillRect(x + unitSize, y + unitSize, 4 * unitSize, 4 * unitSize);
    }
    
    private void drawTokens(Graphics2D g2) {
        for (Player p : logic.getPlayers()) {
            for (int i = 0; i < 4; i++) {
                int pos = p.getTokenPositions()[i];
                Point point = getTokenCoordinates(p, i, pos);
                
                if (point != null) {
                    g2.setColor(p.getColor());
                    g2.fillOval(point.x - unitSize/3, point.y - unitSize/3, unitSize/3 * 2, unitSize/3 * 2);
                    g2.setColor(Color.BLACK);
                    g2.setStroke(new BasicStroke(1));
                    g2.drawOval(point.x - unitSize/3, point.y - unitSize/3, unitSize/3 * 2, unitSize/3 * 2);
                }
            }
        }
    }
    
    private Point getTokenCoordinates(Player p, int tokenIndex, int logicPos) {
        int startX = 20;
        int startY = 20;
        int halfUnit = unitSize / 2;
        
        if (logicPos == -1) {
            int offsetX = (tokenIndex % 2) * 2 * unitSize + unitSize/2;
            int offsetY = (tokenIndex / 2) * 2 * unitSize + unitSize/2;
            
            if (p.getColor() == Color.RED) return new Point(startX + unitSize + offsetX, startY + unitSize + offsetY);
            if (p.getColor() == Color.GREEN) return new Point(startX + 10*unitSize + offsetX, startY + unitSize + offsetY);
            if (p.getColor() == Color.YELLOW) return new Point(startX + 10*unitSize + offsetX, startY + 10*unitSize + offsetY);
            if (p.getColor() == Color.BLUE) return new Point(startX + unitSize + offsetX, startY + 10*unitSize + offsetY);
        }
        
        Point[] pathPoints = getPathPoints(startX, startY);
        
        if (logicPos >= 0 && logicPos < 52) {
             int globalIndex = (logicPos + p.getStartingOffset()) % 52;
             Point gridPoint = pathPoints[globalIndex];
             return new Point(gridPoint.x + halfUnit, gridPoint.y + halfUnit);
        }
        
        if (logicPos >= 52 && logicPos <= 56) {
             if (p.getColor() == Color.RED) return new Point(startX + (logicPos - 51)*unitSize + halfUnit, startY + 7*unitSize + halfUnit);
             if (p.getColor() == Color.GREEN) return new Point(startX + 7*unitSize + halfUnit, startY + (logicPos - 51)*unitSize + halfUnit);
             if (p.getColor() == Color.YELLOW) return new Point(startX + (13 - (logicPos - 52))*unitSize + halfUnit, startY + 7*unitSize + halfUnit);
             if (p.getColor() == Color.BLUE) return new Point(startX + 7*unitSize + halfUnit, startY + (13 - (logicPos - 52))*unitSize + halfUnit);
        }
        
        if (logicPos == 57) {
             return new Point(startX + 7*unitSize + halfUnit, startY + 7*unitSize + halfUnit);
        }

        return null;
    }

    private void drawInfoPanel(Graphics2D g2) {
        int infoX = 15 * unitSize + 40;
        int infoY = 50;
        
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 20));
        g2.drawString("Ludo Game", infoX, infoY);
        
        Player p = logic.getCurrentPlayer();
        g2.setColor(p.getColor());
        g2.drawString("Turn: " + p.getName(), infoX, infoY + 40);
        
        g2.setColor(Color.BLACK);
        g2.drawString("Dice:", infoX, infoY + 80);
        
        g2.setColor(Color.WHITE);
        g2.fillRect(infoX, infoY + 90, 60, 60);
        g2.setColor(Color.BLACK);
        g2.drawRect(infoX, infoY + 90, 60, 60);
        
        if (logic.isDiceRolled()) {
            g2.setFont(new Font("Arial", Font.BOLD, 40));
            g2.drawString(String.valueOf(logic.getDiceValue()), infoX + 15, infoY + 135);
        } else {
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            g2.drawString("Click to Roll", infoX, infoY + 125);
        }
        
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        g2.drawString(logic.hasValidMove() || !logic.isDiceRolled() ? "" : "No Move! Waiting...", infoX, infoY + 180);
    }
    
    private Point[] getPathPoints(int startX, int startY) {
        Point[] pts = new Point[52];
        int idx = 0;
        for(int c=1; c<=5; c++) pts[idx++] = new Point(startX + c*unitSize, startY + 6*unitSize); 
        for(int r=5; r>=0; r--) pts[idx++] = new Point(startX + 6*unitSize, startY + r*unitSize); 
        pts[idx++] = new Point(startX + 7*unitSize, startY + 0); 
        for(int r=0; r<=5; r++) pts[idx++] = new Point(startX + 8*unitSize, startY + r*unitSize); 
        for(int c=9; c<=14; c++) pts[idx++] = new Point(startX + c*unitSize, startY + 6*unitSize); 
        pts[idx++] = new Point(startX + 14*unitSize, startY + 7*unitSize); 
        for(int c=14; c>=9; c--) pts[idx++] = new Point(startX + c*unitSize, startY + 8*unitSize); 
        for(int r=9; r<=14; r++) pts[idx++] = new Point(startX + 8*unitSize, startY + r*unitSize); 
        pts[idx++] = new Point(startX + 7*unitSize, startY + 14*unitSize); 
        for(int r=14; r>=9; r--) pts[idx++] = new Point(startX + 6*unitSize, startY + r*unitSize); 
        for(int c=5; c>=0; c--) pts[idx++] = new Point(startX + c*unitSize, startY + 8*unitSize); 
        pts[idx++] = new Point(startX + 0, startY + 7*unitSize); 
        pts[idx++] = new Point(startX + 0, startY + 6*unitSize); 
        
        return pts;
    }
}
```
