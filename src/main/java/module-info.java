module com.example.triviagames {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;

    opens com.example.triviagames to javafx.fxml;
    exports com.example.triviagames;
}