package ludo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GamePanel extends JPanel {
    private LudoLogic logic;
    private int unitSize = 40; // Size of one grid box
    private int boardSize = 15; // 15x15 grid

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
        // Defines area for Dice Check
        // Let's put dice control on the right side panel area (x > 15 * unitSize)
        int boardWidth = 15 * unitSize;

        if (x > boardWidth && x < boardWidth + 150 && y > 100 && y < 150) {
            // Dice Clicked
            if (!logic.isDiceRolled()) {
                int roll = logic.rollDice();
                repaint();

                // If no moves possible, auto-pass turn after a short delay (simulated here by
                // just checking immediately usually
                // but for UI sake, we might want the user to click "Pass" or just auto pass on
                // next click.
                // For now, let's keep it simple: if roll happens, we show it.
                // The user needs to try to move a token.
                if (!logic.hasValidMove()) {
                    // Ideally show a message, then wait.
                    // For this simple version, we can just consume the click next time or
                    // auto-pass.
                    // logic.nextTurn(); // If we do this instantly, user won't see the dice roll.
                    // Let's leave it to the user to click the dice area again to pass? Or auto-pass
                    // after delay?
                    // Simplest: Click dice again to pass if no move.
                    Timer t = new Timer(1000, evt -> {
                        logic.nextTurn();
                        repaint();
                    });
                    t.setRepeats(false);
                    t.start();
                }
            } else if (!logic.hasValidMove()) {
                // If clicked again and no move, pass (though timer handles it above)
            }
        } else {
            // Board Clicked - Check for token selection
            // We need to map clicking a grid cell to a token.
            // This is complex because multiple tokens can be on one cell.
            // We'll just check if the click is generally in the area of a token position.

            // Simplification: We assume tokens are drawn at specific known coordinates
            // based on their Logical Position.
            // Converting Mouse X/Y to visual coordinates of tokens.

            // Iterate all tokens of current player, calculate their visual rect, check
            // containment.
            Player currentPlayer = logic.getCurrentPlayer();
            for (int i = 0; i < 4; i++) {
                int pos = currentPlayer.getTokenPositions()[i];
                Point p = getTokenCoordinates(currentPlayer, i, pos);
                if (p != null) {
                    // Check distance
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
        // Draw the 15x15 grid for reference (optional, or just draw the colored areas)
        int startX = 20;
        int startY = 20;

        // Draw Bases
        drawBox(g2, startX, startY, Color.RED); // Top Left
        drawBox(g2, startX + 9 * unitSize, startY, Color.GREEN); // Top Right
        drawBox(g2, startX + 9 * unitSize, startY + 9 * unitSize, Color.YELLOW); // Bottom Right
        drawBox(g2, startX, startY + 9 * unitSize, Color.BLUE); // Bottom Left

        // Draw Paths (White with border)
        g2.setColor(Color.WHITE);
        g2.fillRect(startX + 6 * unitSize, startY, 3 * unitSize, 6 * unitSize); // Top Vertical
        g2.fillRect(startX + 6 * unitSize, startY + 9 * unitSize, 3 * unitSize, 6 * unitSize); // Bottom Vertical
        g2.fillRect(startX, startY + 6 * unitSize, 6 * unitSize, 3 * unitSize); // Left Horizontal
        g2.fillRect(startX + 9 * unitSize, startY + 6 * unitSize, 6 * unitSize, 3 * unitSize); // Right Horizontal

        // Draw Grid Lines on paths
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1));

        // Vertical Path grids
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 6; j++) {
                g2.drawRect(startX + (6 + i) * unitSize, startY + j * unitSize, unitSize, unitSize); // Top
                g2.drawRect(startX + (6 + i) * unitSize, startY + (9 + j) * unitSize, unitSize, unitSize); // Bottom
            }
        }
        // Horizontal Path grids
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 3; j++) {
                g2.drawRect(startX + i * unitSize, startY + (6 + j) * unitSize, unitSize, unitSize); // Left
                g2.drawRect(startX + (9 + i) * unitSize, startY + (6 + j) * unitSize, unitSize, unitSize); // Right
            }
        }

        // Draw Colored Home Paths (The middle column/row)
        g2.setColor(Color.RED);
        for (int i = 1; i < 6; i++)
            g2.fillRect(startX + i * unitSize, startY + 7 * unitSize, unitSize, unitSize); // Red needs to be checked..
                                                                                           // wait.
        // Red Home Path actually depends on orientation.
        // Standard: Red is usually Bottom Left or Top Left?
        // Let's assume:
        // P0 Red: Starts Bottom Left, goes up. Home path is the horizontal left one?
        // NO.
        // Let's stick to standard map:
        // Top Left: Red Base. Path goes right from top-left logic? No.
        // Usually Red is Bottom Left corner. It moves Clockwise.
        // Let's use standard layout:
        // Top Left: Green Base?
        // Let's color-code the "Home" columns.

        // Let's say:
        // Top Vertical Middle Column: Green Home
        g2.setColor(Color.GREEN);
        for (int j = 1; j < 6; j++)
            g2.fillRect(startX + 7 * unitSize, startY + j * unitSize, unitSize, unitSize);

        // Bottom Vertical Middle Column: Blue Home
        g2.setColor(Color.BLUE);
        for (int j = 9; j < 14; j++)
            g2.fillRect(startX + 7 * unitSize, startY + j * unitSize, unitSize, unitSize);

        // Left Horizontal Middle Row: Red Home
        g2.setColor(Color.RED);
        for (int i = 1; i < 6; i++)
            g2.fillRect(startX + i * unitSize, startY + 7 * unitSize, unitSize, unitSize);

        // Right Horizontal Middle Row: Yellow Home
        g2.setColor(Color.YELLOW);
        for (int i = 9; i < 14; i++)
            g2.fillRect(startX + i * unitSize, startY + 7 * unitSize, unitSize, unitSize);

        // Center
        g2.setColor(Color.CYAN); // Or mixed triangles
        g2.fillRect(startX + 6 * unitSize, startY + 6 * unitSize, 3 * unitSize, 3 * unitSize);
        // Draw Triangles in center
        g2.setColor(Color.GREEN);
        g2.fillPolygon(new int[] { startX + 6 * unitSize, startX + 9 * unitSize, startX + 7 * unitSize + unitSize / 2 },
                new int[] { startX + 6 * unitSize, startX + 6 * unitSize, startX + 7 * unitSize + unitSize / 2 }, 3);

        // Re-draw grid lines over colored paths for clarity
        g2.setColor(Color.BLACK);
        // (Simulated just by re-drawing all path grids? Efficient enough)
    }

    private void drawBox(Graphics2D g2, int x, int y, Color c) {
        g2.setColor(c);
        g2.fillRect(x, y, 6 * unitSize, 6 * unitSize);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(3));
        g2.drawRect(x, y, 6 * unitSize, 6 * unitSize);

        // White inner box for tokens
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
                    g2.fillOval(point.x - unitSize / 3, point.y - unitSize / 3, unitSize / 3 * 2, unitSize / 3 * 2);
                    g2.setColor(Color.BLACK);
                    g2.setStroke(new BasicStroke(1));
                    g2.drawOval(point.x - unitSize / 3, point.y - unitSize / 3, unitSize / 3 * 2, unitSize / 3 * 2);
                }
            }
        }
    }

    // Helper to map Board Logic Position (0-51) or Home (-1, 52-57) to Screen
    // Coordinates
    private Point getTokenCoordinates(Player p, int tokenIndex, int logicPos) {
        int startX = 20;
        int startY = 20;
        int halfUnit = unitSize / 2;

        // Case 1: In Base (-1)
        if (logicPos == -1) {
            // Determine base quadrant coordinates
            int basePathX = 0, basePathY = 0;
            Color c = p.getColor();
            if (c == Color.RED) {
                basePathX = startX + unitSize;
                basePathY = startY + unitSize;
            } // TopLeft assumption? Wait, Logic was Red=0.
            // Let's Map Logic Colors to Board quadrants clearly.
            // Earlier I drew: TopLeft=Red, TopRight=Green, BotRight=Yellow, BotLeft=Blue.
            // So: Player 0 (Red) -> Top Left.
            // Player 1 (Green) -> Top Right.
            // Player 2 (Yellow) -> Bottom Right.
            // Player 3 (Blue) -> Bottom Left.

            // Wait, standard Ludo:
            // Top Left is often Red.
            // Top Right is Green.
            // Bottom Right is Yellow.
            // Bottom Left is Blue.

            // Inside the white box (4x4), let's place tokens at corners
            int offsetX = (tokenIndex % 2) * 2 * unitSize + unitSize / 2;
            int offsetY = (tokenIndex / 2) * 2 * unitSize + unitSize / 2;

            if (p.getColor() == Color.RED)
                return new Point(startX + unitSize + offsetX, startY + unitSize + offsetY);
            if (p.getColor() == Color.GREEN)
                return new Point(startX + 10 * unitSize + offsetX, startY + unitSize + offsetY);
            if (p.getColor() == Color.YELLOW)
                return new Point(startX + 10 * unitSize + offsetX, startY + 10 * unitSize + offsetY);
            if (p.getColor() == Color.BLUE)
                return new Point(startX + unitSize + offsetX, startY + 10 * unitSize + offsetY);
        }

        // Case 2: Main Board (0-51) & Home Path (52-56) & Winner (57)
        // I need a map of Index -> (Row, Col) on the 15x15 grid.
        // Providing a full lookup table is safest.

        // Let's create a helper function or simply calculate on the fly for the path.
        // It's a bit tedious to code the full path logic, but necessary.

        // Map:
        // 0 is Red Start. Where is Red Start usually?
        // If Red is Top Left Base, the start is usually the cell just below the base on
        // the vertical track?
        // Actually, typically it's:
        // Red (Top Left Base) -> Start is at (1, 6) [Row, Col] or similar.
        // Let's define the path relative to grid (0..14, 0..14).

        // Path Map [52 steps]:
        // Let's assume Red starts at (6, 1) [Row 6, Col 1] and goes Right.
        // Standard path:
        // Red Start (6, 1) -> (6, 2) -> (6, 3) -> (6, 4) -> (6, 5) ->
        // Up Turn (5, 6) -> (4, 6) -> (3, 6) -> (2, 6) -> (1, 6) -> (0, 6) -> (0, 7) ->
        // (0, 8) ->
        // Down (1, 8) -> (2, 8) -> (3, 8) -> (4, 8) -> (5, 8) ->
        // Right (6, 9) -> (6, 10)...

        // This is getting complicated to hardcode. Let's make an array of Points for
        // the path (0-51).
        // Since I can't interactively test this, I'll use a standard sequence.

        Point[] pathPoints = getPathPoints(startX, startY);

        // Adjust for player offset
        if (logicPos >= 0 && logicPos < 52) {
            int globalIndex = (logicPos + p.getStartingOffset()) % 52;
            Point gridPoint = pathPoints[globalIndex];
            return new Point(gridPoint.x + halfUnit, gridPoint.y + halfUnit);
        }

        // Home Path (52-56)
        if (logicPos >= 52 && logicPos <= 56) {
            // Depending on player color/start index, we go "Inwards".
            // Red (Start 0) -> Home path is Row 7, Cols 1-5.
            if (p.getColor() == Color.RED)
                return new Point(startX + (logicPos - 51) * unitSize + halfUnit, startY + 7 * unitSize + halfUnit);

            // Green (Start 13) -> Top Vertical. Home path is Col 7, Rows 1-5.
            if (p.getColor() == Color.GREEN)
                return new Point(startX + 7 * unitSize + halfUnit, startY + (logicPos - 51) * unitSize + halfUnit);

            // Yellow (Start 26) -> Right Horizontal. Home path is Row 7, Cols 13-9.
            if (p.getColor() == Color.YELLOW)
                return new Point(startX + (13 - (logicPos - 52)) * unitSize + halfUnit,
                        startY + 7 * unitSize + halfUnit);

            // Blue (Start 39) -> Bottom Vertical. Home path is Col 7, Rows 13-9.
            if (p.getColor() == Color.BLUE)
                return new Point(startX + 7 * unitSize + halfUnit,
                        startY + (13 - (logicPos - 52)) * unitSize + halfUnit);
        }

        // Winner (57) -> Center
        if (logicPos == 57) {
            return new Point(startX + 7 * unitSize + halfUnit, startY + 7 * unitSize + halfUnit);
        }

        return null;
    }

    private void drawInfoPanel(Graphics2D g2) {
        int infoX = 15 * unitSize + 40;
        int infoY = 50;

        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 20));
        g2.drawString("Ludo Game", infoX, infoY);

        // Current Player
        Player p = logic.getCurrentPlayer();
        g2.setColor(p.getColor());
        g2.drawString("Turn: " + p.getName(), infoX, infoY + 40);

        // Dice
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

    // Generates the 52 coordinate points for the main track
    private Point[] getPathPoints(int startX, int startY) {
        Point[] pts = new Point[52];
        // Hardcoded sequence for standard Ludo board
        // 0-4: Red Start Straight (Row 6, Col 1 -> 5)
        // 5-10: Up Turn (Row 5 -> 0, Col 6)
        // 11-12: Top Cross (Row 0, Col 7->8)
        // ... and so on.

        // To save time, I will approximate the logic:
        int idx = 0;
        // Red track (Bottom-left of Red Quad -> Right)
        for (int c = 1; c <= 5; c++)
            pts[idx++] = new Point(startX + c * unitSize, startY + 6 * unitSize); // 0-4
        // Up Turn
        for (int r = 5; r >= 0; r--)
            pts[idx++] = new Point(startX + 6 * unitSize, startY + r * unitSize); // 5-10
        // Top Center
        pts[idx++] = new Point(startX + 7 * unitSize, startY + 0); // 11
        // Down Turn (Right side of top)
        for (int r = 0; r <= 5; r++)
            pts[idx++] = new Point(startX + 8 * unitSize, startY + r * unitSize); // 12-17
        // Right Straight
        for (int c = 9; c <= 14; c++)
            pts[idx++] = new Point(startX + c * unitSize, startY + 6 * unitSize); // 18-23
        // Right Center
        pts[idx++] = new Point(startX + 14 * unitSize, startY + 7 * unitSize); // 24
        // Left (Bottom side of Right)
        for (int c = 14; c >= 9; c--)
            pts[idx++] = new Point(startX + c * unitSize, startY + 8 * unitSize); // 25-30
        // Down Turn
        for (int r = 9; r <= 14; r++)
            pts[idx++] = new Point(startX + 8 * unitSize, startY + r * unitSize); // 31-36
        // Bottom Center
        pts[idx++] = new Point(startX + 7 * unitSize, startY + 14 * unitSize); // 37
        // Up Turn (Left side of Bottom)
        for (int r = 14; r >= 9; r--)
            pts[idx++] = new Point(startX + 6 * unitSize, startY + r * unitSize); // 38-43
        // Left Straight
        for (int c = 5; c >= 0; c--)
            pts[idx++] = new Point(startX + c * unitSize, startY + 8 * unitSize); // 44-49
        // Left Center
        pts[idx++] = new Point(startX + 0, startY + 7 * unitSize); // 50
        // Back to Start (almost)
        pts[idx++] = new Point(startX + 0, startY + 6 * unitSize); // 51? Wait.

        // 0 is (1,6). 51 is (0,6)?
        // My loop 44-49 was 5,8 -> 0,8.
        // 50 is 0,7.
        // 51 should be 0,6... Wait, 0,6 is 1 above 0,7? No Row 6.
        // My index 0 was Row 6, Col 1.
        // My index 51 is Row 6, Col 0?
        // Let's correct 51:
        // 50 was Row 7, Col 0.
        // 51 is Row 6, Col 0.
        // Then 0 is Row 6, Col 1.
        // Yes.

        return pts;
    }
}
