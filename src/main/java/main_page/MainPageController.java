package main_page;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Button;

import java.util.*;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.collections.FXCollections;

import java.awt.event.ActionEvent;
import java.io.IOException;

import org.json.JSONArray;
import org.json.JSONObject;
import user_management.UserManagementStatistics;

import java.nio.file.Files;
import java.nio.file.Paths;

public class MainPageController {

    @FXML private Label welcomeText;
    @FXML private Button addUserButton;
    @FXML private Button game1Button;
    @FXML private ComboBox player1ComboBox;
    @FXML private ComboBox player2ComboBox;

    private JSONObject jsonSettings = new JSONObject();

    private final Random random = new Random();
    @FXML
    protected void initialize(){

        loadJson();

        try {
            String content = new String(Files.readAllBytes(Paths.get("src/main/databases/stats.json")));
            JSONArray users = new JSONArray(content);

            for (int i = 0; i < users.length(); i++) {
                String username = users.getJSONObject(i).getString("username");
                player1ComboBox.getItems().add(username);
                player2ComboBox.getItems().add(username);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        player1ComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            player2ComboBox.getItems().remove(newVal);
            if (oldVal != null) {
                player2ComboBox.getItems().add(oldVal);
                FXCollections.sort(player1ComboBox.getItems());
            }
        });

        player2ComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            player1ComboBox.getItems().remove(newVal);
            if (oldVal != null) {
                player1ComboBox.getItems().add(oldVal);
                FXCollections.sort(player2ComboBox.getItems());

            }
        });
    }

    protected void loadJson(){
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
    protected void handleAddUser(){
        FXMLLoader fxmlLoader = new FXMLLoader(MainPageApplication.class.getResource("/user_management/user-management-scene-1.fxml"));
        try {

            Stage stage = (Stage) addUserButton.getScene().getWindow();
            Scene scene = new Scene(fxmlLoader.load());

            scene.getStylesheets().add(getClass().getResource("/user_management/style1.css").toExternalForm());

            stage.setScene(scene);
            stage.setTitle("Add user scene");
            stage.setMaximized(false);
            stage.setMaximized(true);//change to false to have it small version

            stage.show();
        }catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    protected void handleShowStats(){

        String playerSelected = player1ComboBox.getValue().toString();

        FXMLLoader fxmlLoader = new FXMLLoader(MainPageApplication.class.getResource("/user_management/user-management-scene-2.fxml"));


        try {

            Stage stage = (Stage) addUserButton.getScene().getWindow();
            Scene scene = new Scene(fxmlLoader.load());

            UserManagementStatistics ctrler = fxmlLoader.getController();
            ctrler.setPlayerUsername(playerSelected);

            scene.getStylesheets().add(getClass().getResource("/user_management/style2.css").toExternalForm());

            stage.setScene(scene);
            stage.setTitle("User stats");
            stage.setMaximized(false);
            stage.setMaximized(true);//change to false to have it small version

            stage.show();
        }catch (IOException e) {
            e.printStackTrace();
        }


    }

    @FXML
    protected void handleGame1() {

        // Since the settings scene is just a popup, eventual changes to settings need to be reloaded
        loadJson();

        System.out.println(jsonSettings.getBoolean("randomizeWhitePlayer"));

        if (!jsonSettings.getBoolean("randomizeWhitePlayer")) {
            // Let player 1 be white
            jsonSettings.put("player1", player1ComboBox.getValue());
            jsonSettings.put("player2", player2ComboBox.getValue());
        } else {
            if (random.nextBoolean()) {
                jsonSettings.put("player1", player1ComboBox.getValue());
                jsonSettings.put("player2", player2ComboBox.getValue());
            } else {
                jsonSettings.put("player2", player1ComboBox.getValue());
                jsonSettings.put("player1", player2ComboBox.getValue());
            }
        }

        if (player1ComboBox.getValue() != null && player2ComboBox.getValue() != null){

            jsonSettings.put("player1", player1ComboBox.getValue());
            jsonSettings.put("player2", player2ComboBox.getValue());
        }else{
            jsonSettings.put("player1", "No player selected");
            jsonSettings.put("player2", "No player selected");
        }

        try {
            Files.write(Paths.get("src/main/databases/settings.json"), jsonSettings.toString(4).getBytes());
        }catch (IOException e){
            e.printStackTrace();
        }

        loadJson();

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
    }

    @FXML
    protected void handleGame2(){
        System.out.println("handleGame2");
    }

    @FXML
    protected void handleSettings(){
        FXMLLoader fxmlLoader = new FXMLLoader(MainPageApplication.class.getResource("/user_management/settings-scene-1.fxml"));
        try {

            Stage stage = new Stage();
            Scene scene = new Scene(fxmlLoader.load());

            scene.getStylesheets().add(getClass().getResource("/user_management/style1.css").toExternalForm());

            stage.setScene(scene);
            stage.setTitle("Settings");
            stage.setMaximized(false);
            stage.setMaximized(true);//change to false to have it small version

            stage.show();
        }catch (IOException e) {
            e.printStackTrace();
        }

    }
}
