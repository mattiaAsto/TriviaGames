package main_page;

import javafx.application.Application;

/**
 * <H1>Launcher class</H1>
 * Class used as entrypoint for the whole program
 *
 * Launches {@link MainPageApplication} with {@code main-page-scene-1.fxml} as first scene
 */


public class Launcher {
    public static void main(String[] args) {
        Application.launch(MainPageApplication.class, args);
    }
}
