package main_page;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Button;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.awt.event.ActionEvent;
import java.io.IOException;


public class MainPageController {

    @FXML private Label welcomeText;
    @FXML private Button addUserButton;
    @FXML private Button game1Button;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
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
        System.out.println("handleShowStats");
    }

    @FXML
    protected void handleGame1(){
        FXMLLoader fxmlLoader = new FXMLLoader(MainPageApplication.class.getResource("/game_1/game-1-scene-1.fxml"));
        try {

            Stage stage = (Stage) game1Button.getScene().getWindow();
            Scene scene = new Scene(fxmlLoader.load());

            scene.getStylesheets().add(getClass().getResource("/game_1/style1.css").toExternalForm());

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
}
