package object_classes;

import java.util.ArrayList;

/**
 * Class representing a specific training level for Game 2.
 * It stores the initial position of the pieces, the instructions for the player,
 * and the correct sequence of moves to solve the level.
 */
public class Level {

    public int levelId;
    public String levelName;
    public String instruction;

    // Format: {String type, String color, int[] position}
    public ArrayList<Object[]> initialPieces = new ArrayList<>();

    // Format: { {startY, startX}, {targetY, targetX} }
    public ArrayList<int[][]> expectedMoves = new ArrayList<>();

    public Level(int id, String name, String instruction) {
        this.levelId = id;
        this.levelName = name;
        this.instruction = instruction;
    }

    public void addInitialPiece(String type, String color, int[] position) {
        this.initialPieces.add(new Object[]{type, color, position});
    }

    public void addExpectedMove(int[] start, int[] target) {
        this.expectedMoves.add(new int[][]{start, target});
    }

    /**
     * Static factory method to generate a list of predefined training levels.
     * @return An ArrayList containing the configured levels.
     */
    public static ArrayList<Level> generateLevels() {
        ArrayList<Level> levels = new ArrayList<>();

        // ==========================================
        // LEVEL 1: Back Rank Mate in 1
        // ==========================================
        Level lvl1 = new Level(1, "Level 1: Easy Mate", "Find the checkmate in 1 move.");

        // Setup pieces
        lvl1.addInitialPiece("King", "black", new int[]{0, 6});
        lvl1.addInitialPiece("Pawn", "black", new int[]{1, 5});
        lvl1.addInitialPiece("Pawn", "black", new int[]{1, 6});
        lvl1.addInitialPiece("Pawn", "black", new int[]{1, 7});
        lvl1.addInitialPiece("Rook", "white", new int[]{7, 0});
        lvl1.addInitialPiece("King", "white", new int[]{7, 4});

        // Solution: White Rook moves from {7,0} to {0,0}
        lvl1.addExpectedMove(new int[]{7, 0}, new int[]{0, 0});

        levels.add(lvl1);

        // ==========================================
        // LEVEL 2: Mate in 2
        // ==========================================
        Level lvl2 = new Level(2, "Level 2: Mate in 2", "Force a checkmate in 2 moves.");

        lvl2.addInitialPiece("King", "black", new int[]{0, 7});
        lvl2.addInitialPiece("Pawn", "black", new int[]{1, 7});
        lvl2.addInitialPiece("Queen", "white", new int[]{2, 6});
        lvl2.addInitialPiece("Rook", "white", new int[]{7, 7});
        lvl2.addInitialPiece("King", "white", new int[]{7, 0});

        // Move 1 (White): Queen to h7 {2,6} -> {1,7} (Sacrifice)
        lvl2.addExpectedMove(new int[]{2, 6}, new int[]{1, 7});
        // Move 2 (Black Bot): King eats Queen {0,7} -> {1,7}
        lvl2.addExpectedMove(new int[]{0, 7}, new int[]{1, 7});
        // Move 3 (White): Rook to h7 checkmate {7,7} -> {7,7} Wait, column H is index 7.
        // Rook {7,7} to {1,7} is mate.
        lvl2.addExpectedMove(new int[]{7, 7}, new int[]{2, 7});

        levels.add(lvl2);

        return levels;
    }
}