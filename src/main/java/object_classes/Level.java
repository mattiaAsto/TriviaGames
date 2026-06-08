package object_classes;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

/**
 * Class representing a specific training level for Game 2.
 * It reads data from levels.json to dynamically create puzzles.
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
     * Reads the levels.json database and generates the Level objects dynamically.
     * @return An ArrayList containing the configured levels.
     */
    public static ArrayList<Level> generateLevels() {
        ArrayList<Level> levels = new ArrayList<>();

        try {
            // Read the JSON file
            String content = new String(Files.readAllBytes(Paths.get("src/main/databases/levels.json")));
            JSONArray jsonLevels = new JSONArray(content);

            // Loop through each level in the JSON array
            for (int i = 0; i < jsonLevels.length(); i++) {
                JSONObject jsonLevel = jsonLevels.getJSONObject(i);

                int id = jsonLevel.getInt("id");
                String name = jsonLevel.getString("name");
                String instruction = jsonLevel.getString("instruction");

                Level newLevel = new Level(id, name, instruction);

                // Extract the pieces
                JSONArray piecesArray = jsonLevel.getJSONArray("pieces");
                for (int j = 0; j < piecesArray.length(); j++) {
                    JSONObject piece = piecesArray.getJSONObject(j);
                    String type = piece.getString("type");
                    String color = piece.getString("color");
                    JSONArray posArray = piece.getJSONArray("pos");

                    int[] pos = new int[]{posArray.getInt(0), posArray.getInt(1)};
                    newLevel.addInitialPiece(type, color, pos);
                }

                // Extract the moves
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
            System.out.println("Could not load levels.json. Check the file path!");
            e.printStackTrace();
        }

        return levels;
    }
}