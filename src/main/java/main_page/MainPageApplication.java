package main_page;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainPageApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MainPageApplication.class.getResource("main-page-scene-1.fxml"));

        Scene scene = new Scene(fxmlLoader.load());

        scene.getStylesheets().add(getClass().getResource("/main_page/style.css").toExternalForm());

        stage.setScene(scene);
        stage.setTitle("Main page!");
        stage.setMaximized(true); //change to false to have it small version

        stage.show();
    }
}
