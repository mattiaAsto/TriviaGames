package main_page;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for the first scene {@code main-page-scene-1}
 */


public class MainPageController {

    public Button statsButton;


    final Stage stage = new Stage();

    public Label titleLabel;

    public Label subtitleLabel;

    public ComboBox player1ComboBox;
    public ComboBox player2ComboBox;

    public Button addUserButton;

    public Button game1Button;
    public Button game2Button;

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
        System.out.println("Game1");
    }

    @FXML
    protected void handleGame2(){
        System.out.println("Game2");
    }
}
