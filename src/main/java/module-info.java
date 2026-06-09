module main_page {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.json;
    requires javafx.media;
    requires org.kordamp.bootstrapfx.core;
    requires java.desktop;

    opens main_page to javafx.fxml;
    exports main_page;

    opens game_1 to javafx.fxml;
    exports game_1;

    opens game_2 to javafx.fxml;
    exports game_2;

    opens user_management to javafx.fxml;
    exports  user_management;
}