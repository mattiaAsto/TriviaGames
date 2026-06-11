package user_management;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import main_page.MainPageApplication;
import object_classes.Player;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class UserManagementStatistics {

    @FXML
    protected Button backButton;
    @FXML
    protected Label playerNameLabel;
    @FXML
    protected Label gamesPlayedValue;
    @FXML
    protected Label winsValue;
    @FXML
    protected Label lossesValue;
    @FXML
    protected Label tiesValue;
    @FXML
    protected Label winRateValue;


    private String username;
    private JSONObject user = null;

    @FXML
    protected void initialize() {
    }

    public void initializeUsernameAndStats(String username) {
        this.username = username;
        playerNameLabel.setText(username);


        JSONArray users = Player.getJsonDataArray("stats");
        for (int i = 0; i < users.length(); i++) {
            System.out.println(users.getJSONObject(i).getString("username"));
            System.out.println(username);
            if (users.getJSONObject(i).getString("username").equals(username)) {
                user = users.getJSONObject(i);
                break;
            }
        }


        if (user != null) {
            System.out.println("entered stats");

            int wins = user.getInt("wins");
            int losses = user.getInt("losses");
            int ties = user.getInt("ties");

            int total = wins + losses + ties;

            winsValue.setText(Integer.toString(wins));
            lossesValue.setText(Integer.toString(losses));
            tiesValue.setText(Integer.toString(ties));

            gamesPlayedValue.setText(Integer.toString(total));


            if (total != 0) {

                // UGLY ASS DOUBLE CASTING cause I need an int for the display
                int winRаte = (int) (((float) wins / total) * 100);
                // YESSSS  I know it approximates by defect, but I don't give a ...
                // thinking about it, could have converted float to string and sliced it...

                // guess I'll do it then...
                float tempRate = (float) (wins * 100) / total;

                String winRate = Float.toString(tempRate).substring(0, 2);

                // WHELPPP I think Float.toString also approximates by defect :((((( I'm cooked

                // HEHEHEHEEHHEHEHEHEHEHEEHHEHE took me some time to figure out how to have same name of the variable even
                // though I can't really make it another type, check out the 'a', it's the cyrillic one ehehhheheheh

                // WHELPPPPPP NUMBER 2, slicing cuts the 100% to 10%, gotta approximate the float then

                winRate = Float.toString(Math.round(tempRate));

                winRateValue.setText(winRate + "%");


            } else {
                winRateValue.setText("Not enough data");
            }


        }

    }

    @FXML
    protected void handleBack() {
        FXMLLoader fxmlLoader = new FXMLLoader(MainPageApplication.class.getResource("/main_page/main-page-scene-1.fxml"));
        try {

            Stage stage = (Stage) backButton.getScene().getWindow();
            Scene scene = new Scene(fxmlLoader.load());

            scene.getStylesheets().add(getClass().getResource("/main_page/style.css").toExternalForm());

            stage.setScene(scene);
            stage.setTitle("Home page");
            stage.setMaximized(false);
            stage.setMaximized(true);//change to false to have it small version

            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    protected void handleDelete() {

        try {
            String content = new String(Files.readAllBytes(Paths.get("src/main/databases/stats.json")));
            JSONArray users = new JSONArray(content);

            for (int i = 0; i < users.length(); i++) {
                String foundUsername = users.getJSONObject(i).getString("username");
                System.out.println(foundUsername + " " + username);
                if (foundUsername.equals(username)) {
                    users.remove(i);
                }

                try {
                    Files.write(Paths.get("src/main/databases/stats.json"), users.toString(4).getBytes());
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }


        } catch (IOException e) {
            e.printStackTrace();
        }

        handleBack();
    }

}
