package main_page;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;


public class MainPageController {

    private Stage stage = new Stage();

    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }

    @FXML
    protected void changeScene(){
        System.out.println("ciao");
        FXMLLoader fxmlLoader = new FXMLLoader(MainPageApplication.class.getResource("/game_1/game-1-scene-1.fxml"));
        try {
            Scene scene = new Scene(fxmlLoader.load());
            stage.setScene(scene);
            stage.setTitle("Change scene");
            stage.show();
        }catch (IOException e) {
            System.out.println("Something went wrong" + e.getMessage());
        }
    }

    @FXML
    protected void handleAddUser(){
        System.out.println("handleAddUser");
    }

    @FXML
    protected void handleShowStats(){
        System.out.println("handleShowStats");
    }

    @FXML
    protected void handleGame1(){
        System.out.println("handleGame1");
    }

    @FXML
    protected void handleGame2(){
        System.out.println("handleGame2");
    }
}
