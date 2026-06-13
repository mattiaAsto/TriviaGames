package object_classes;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Class representing a player/user of the game
 */
public class Player {

    public String username;
    public int wins;
    public int losses;
    public int ties;

    /**
     * Initialize a new player (Constructor)
     *
     * @param un short for username
     */
    public Player(String un) {
        username = un;
        wins = 0;
        losses = 0;
        ties = 0;
    }

    /**
     * Method to retrieve players database
     *
     * @param fileName name of database
     * @return JSONArray object with all players
     */
    public static JSONArray getJsonDataArray(String fileName) {
        JSONArray data = new JSONArray();
        try {
            String content = new String(
                    Files.readAllBytes(
                            Paths.get("src/main/databases/" + fileName + ".json")));
            data = new JSONArray(content);

        } catch (IOException e) {
            e.getStackTrace();
        }

        return data;
    }

    /**
     * Add new (self) player to json database
     */
    public void addToDatabase() {
        JSONArray users = getJsonDataArray("stats");

        JSONObject user = new JSONObject();
        user.put("username", this.username);
        user.put("wins", this.wins);
        user.put("losses", this.losses);
        user.put("ties", this.ties);

        users.put(user);

        try {
            Files.write(Paths.get("src/main/databases/stats.json"), users.toString(4).getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

}
