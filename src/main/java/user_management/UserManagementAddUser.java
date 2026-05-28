package user_management;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import main_page.MainPageApplication;
import object_classes.Player;
import org.json.JSONArray;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;


public class UserManagementAddUser {
    @FXML private TextField usernameField;
    @FXML private Button confirmButton;
    @FXML private Button cancelButton;
    @FXML private Label errorLabel;

    @FXML
    protected void handleCancel(){

        FXMLLoader fxmlLoader = new FXMLLoader(MainPageApplication.class.getResource("/main_page/main-page-scene-1.fxml"));
        try {

            Stage stage = (Stage) cancelButton.getScene().getWindow();
            Scene scene = new Scene(fxmlLoader.load());

            scene.getStylesheets().add(getClass().getResource("/main_page/style.css").toExternalForm());

            stage.setScene(scene);
            stage.setTitle("Home page");
            stage.setMaximized(false);
            stage.setMaximized(true);//change to false to have it small version

            stage.show();
        }catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    protected void handleConfirm() {

        JSONArray users = Player.getJsonDataArray("stats");

        String[] usernames = new String[users.length()];
        for (int i = 0; i < users.length(); i++){
            usernames[i] = users.getJSONObject(i).getString("username");
        }

        if (Arrays.asList(usernames).stream().
                map(String::toLowerCase)
                .collect(Collectors.toList())
                .contains(usernameField
                        .getText()
                        .toLowerCase())){
            errorLabel.setText("Username already exists");
        } else {
            Player newPlayer = new Player(usernameField.getText());
            newPlayer.addToDatabase();
            errorLabel.setText("User created !!");

            handleCancel();
        }
    }
}
