package game_1;

import javafx.fxml.FXML;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Button;

import java.util.*;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.collections.FXCollections;

import java.io.IOException;

import main_page.MainPageApplication;
import main_page.MainPageController;
import org.json.JSONArray;
import org.json.JSONObject;
import user_management.UserManagementStatistics;

import java.nio.file.Files;
import java.nio.file.Paths;


public class Game1_EndGame_Controller {

    @FXML Label reasonLabel;
    @FXML Label winnerLabel;

    private JSONObject jsonSettings;

    private Game_1_Controller ctrlr;

    protected void setController(Game_1_Controller ctrlr){
        this.ctrlr = ctrlr;
    }


    @FXML
    protected void initialize(){
        try {
            String content = new String(
                    Files.readAllBytes(
                            Paths.get("src/main/databases/settings.json")));
            jsonSettings = new JSONObject(content);

        }catch (IOException e){
            e.getStackTrace();
        }
    }

    @FXML
    protected void handleRematch(){
        String player1Username = jsonSettings.getString("player1");
        String player2Username = jsonSettings.getString("player2");

        jsonSettings.put("player1", player2Username);
        jsonSettings.put("player2", player1Username);

        try {
            Files.write(Paths.get("src/main/databases/settings.json"), jsonSettings.toString(4).getBytes());
        }catch (IOException e){
            e.printStackTrace();
        }

        FXMLLoader fxmlLoader = new FXMLLoader(MainPageApplication.class.getResource("/game_1/game-1-scene-1.fxml"));
        try {

            Stage stage = new Stage();
            Scene scene = new Scene(fxmlLoader.load());

            if (!jsonSettings.getBoolean("tabletMode")){
                scene.getStylesheets().add(getClass().getResource("/game_1/style1.css").toExternalForm());
            } else {
                scene.getStylesheets().add(getClass().getResource("/game_1/styleTablet.css").toExternalForm());
            }

            stage.setScene(scene);
            stage.setTitle("Game 1 scene");
            stage.setMaximized(false);
            stage.setMaximized(true);//change to false to have it small version

            stage.show();
        }catch (IOException e) {
            e.printStackTrace();
        }

        handleExit();

    }

    @FXML
    protected void handleReplay(){
        Stage stage = (Stage) reasonLabel.getScene().getWindow();
        stage.close();

        try{
            ctrlr.board.whiteCheckMate = false;
            ctrlr.board.blackCheckMate = false;
            ctrlr.board.draw = false;
            ctrlr.runReplay();
        } catch (InterruptedException e){
            e.printStackTrace();
        }
    }

    @FXML
    protected void handleExit(){

        Stage boardStage = (Stage) ctrlr.player2Label.getScene().getWindow();
        boardStage.close();

        Stage stage = (Stage) reasonLabel.getScene().getWindow();
        stage.close();
    }

}
