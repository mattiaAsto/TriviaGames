package main_page;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 *
 * Application to launch first scene
 *
 */


public class MainPageApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {


        try{
            FXMLLoader fxmlLoader = new FXMLLoader(MainPageApplication.class.getResource("main-page-scene-1.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 320, 240);
            stage.setTitle("Hello!");
            scene.getStylesheets().add(getClass().getResource("/main_page/style.css").toExternalForm());
            stage.setScene(scene);
            stage.show();
        } catch (NullPointerException npe){
            System.out.println("NullPointerException occurred");
        }
    }
}
