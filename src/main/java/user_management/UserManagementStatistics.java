package user_management;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import main_page.MainPageApplication;

import javafx.scene.control.*;
import org.json.JSONArray;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class UserManagementStatistics {

    @FXML protected Button backButton;
    @FXML protected Label playerNameLabel;

    private String username;

    void initiate(){}

    public void setPlayerUsername(String username){
        this.username = username;
        playerNameLabel.setText(username);
    }

    @FXML
    protected void handleBack(){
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
        }catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    protected void handleDelete(){

        try {
            String content = new String(Files.readAllBytes(Paths.get("src/main/databases/stats.json")));
            JSONArray users = new JSONArray(content);

            for (int i = 0; i < users.length(); i++){
                String foundUsername = users.getJSONObject(i).getString("username");
                System.out.println(foundUsername + " " + username);
                if (foundUsername.equals(username)){
                    users.remove(i);
                }

                try {
                    Files.write(Paths.get("src/main/databases/stats.json"), users.toString(4).getBytes());
                }catch (IOException e){
                    e.printStackTrace();
                }
            }



        } catch (IOException e) {
            e.printStackTrace();
        }

        handleBack();
    }

}
