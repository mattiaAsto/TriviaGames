package object_classes;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

/**
 * Class representing a specific training level for Game 2 (Puzzle Mode).
 * It reads data from a JSON file (levels.json) to dynamically create chess puzzles.
 */
public class Level {

    public int levelId;
    public String levelName;
    public String instruction;

    // Stores the initial pieces for the board.
    // Format: {String type, String color, int[] position}
    public ArrayList<Object[]> initialPieces = new ArrayList<>();

    // Stores the sequence of valid moves to complete the puzzle.
    // Format: { {startY, startX}, {targetY, targetX} }
    public ArrayList<int[][]> expectedMoves = new ArrayList<>();

    /**
     * Constructor for the Level class.
     *
     * @param id The unique identifier of the level.
     * @param name The descriptive name of the level.
     * @param instruction The hint or instruction given to the player.
     */
    public Level(int id, String name, String instruction) {
        this.levelId = id;
        this.levelName = name;
        this.instruction = instruction;
    }

    /**
     * Adds a piece to the initial layout of the board.
     *
     * @param type The type of the piece (e.g., "King", "Queen").
     * @param color The color of the piece ("white" or "black").
     * @param position The position array [y, x].
     */
    public void addInitialPiece(String type, String color, int[] position) {
        this.initialPieces.add(new Object[]{type, color, position});
    }

    /**
     * Adds an expected valid move to the solution array.
     *
     * @param start The starting coordinates [y, x].
     * @param target The target coordinates [y, x].
     */
    public void addExpectedMove(int[] start, int[] target) {
        this.expectedMoves.add(new int[][]{start, target});
    }

    /**
     * Reads the levels.json database and generates the Level objects dynamically.
     *
     * @return An ArrayList containing all the configured levels from the file.
     */
    public static ArrayList<Level> generateLevels() {
        ArrayList<Level> levels = new ArrayList<>();

        try {
            // Read the JSON file from the databases directory
            String content = new String(Files.readAllBytes(Paths.get("src/main/databases/levels.json")));
            JSONArray jsonLevels = new JSONArray(content);

            // Loop through each level in the JSON array
            for (int i = 0; i < jsonLevels.length(); i++) {
                JSONObject jsonLevel = jsonLevels.getJSONObject(i);

                int id = jsonLevel.getInt("id");
                String name = jsonLevel.getString("name");
                String instruction = jsonLevel.getString("instruction");

                Level newLevel = new Level(id, name, instruction);

                // Extract and store the pieces
                JSONArray piecesArray = jsonLevel.getJSONArray("pieces");
                for (int j = 0; j < piecesArray.length(); j++) {
                    JSONObject piece = piecesArray.getJSONObject(j);
                    String type = piece.getString("type");
                    String color = piece.getString("color");
                    JSONArray posArray = piece.getJSONArray("pos");

                    int[] pos = new int[]{posArray.getInt(0), posArray.getInt(1)};
                    newLevel.addInitialPiece(type, color, pos);
                }

                // Extract and store the sequence of correct moves
                JSONArray movesArray = jsonLevel.getJSONArray("moves");
                for (int j = 0; j < movesArray.length(); j++) {
                    JSONArray move = movesArray.getJSONArray(j);

                    JSONArray startArray = move.getJSONArray(0);
                    JSONArray targetArray = move.getJSONArray(1);

                    int[] start = new int[]{startArray.getInt(0), startArray.getInt(1)};
                    int[] target = new int[]{targetArray.getInt(0), targetArray.getInt(1)};

                    newLevel.addExpectedMove(start, target);
                }

                levels.add(newLevel);
            }

        } catch (IOException e) {
            System.out.println("Warning: Could not load levels.json. Check the file path.");
            e.printStackTrace();
        }

        return levels;
    }
}
/*
                                @@@@@
                                @@@@@@   @@@@@
                          @@@@  @@@@@@  @@@@@@
                         @@@@@@ @@@@@@@@@@@@@@
                          @@@@@@ @@@@@@@@@@@@
          @@@             @@@@@@@@@@@@@@@@@@@
          @@@@@            @@@@@@@@@@@@@@@@@@
          @@@@@@@           @@@@@@@@@@@@@@@@@
          @@@@@@@@@          @@@@@@@@@@@@@@@@@
          @@@@@@@@@@@        @@@@@@@@@@@@@@@@@
          @@@@@@@@@@@@@   @@@@@@@@@@@@@@@@@@@
          @@@@@@@@@@@@@@  @@@@@@@@@@@@@@@@@@
          @@@@@@@@@@@@@@@@ @@@@ @@@@@@@@@@
          @@@@@@@@@@@@@@@@@          @@@@
          @@@@@@@@@@@@@@@@@@@         @@@
          @@@@@@@@@@@@@@@@@@@@        @@@
          @@@@@@@@@@%###%@@@@@@        @@
          @@@@@@@=-==++****@@@@@       @@
          @@@@@=:.:-==+****#@@-@@@    @@@
          @@@@*=---==++*****@@.:@@@@@@@@
          @@@@*++=++++*****#@#  .@@@@@@
         @@@@@@**++*******#@@.   :@@@@@
         @@@- @@%********@@*      -@@@@
        @@@+   :%@@@@@@@%-         -@@@
       @@@@:                       .*@@
      @@@@#                          %@@
     @@@@@-                          .@@@
   @@@@@@@.                           =@@@
   @@@ @@#                            .@@@
  @@@ @@@.                             :@@@
   @@ @@%                              .%@@
   @@@@@*                               :@@
   @@@@@:                                %@@
    @@@%                                 +@@
   @@@@*                                 -@@
   @@@@-                                 .@@@
 @@@@@@.                                  @@@
@@@@@@#              .::-:.               @@@
@@@@@@+           =%@@@@@@@@@*.           @@@
 @@@@@-        -%@@@@@     @@@@%.        .@@@
    @@:      -@@@@            @@@+       :@@@
    @@:   .=@@@@                @@%.     =@@@
    @@*.:*@@@                    @@@:    #@@
    @@@@@@@                       @@@*.:*@@
                                    @@@@@@
 */