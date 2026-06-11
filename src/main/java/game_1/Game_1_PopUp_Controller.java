package game_1;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.util.function.Consumer;

public class Game_1_PopUp_Controller {

    @FXML
    Button choiceQueen;
    @FXML
    Button choiceBishop;
    @FXML
    Button choiceRook;
    @FXML
    Button choiceKnight;

    private Consumer<String> onConfirm;

    public void setOnConfirm(Consumer<String> onConfirm) {
        this.onConfirm = onConfirm;
    }

    @FXML
    protected void initialize() {
        choiceQueen.setOnMouseClicked(event -> handlePromotionChoice("QU"));
        choiceBishop.setOnMouseClicked(event -> handlePromotionChoice("BI"));
        choiceKnight.setOnMouseClicked(event -> handlePromotionChoice("KN"));
        choiceRook.setOnMouseClicked(event -> handlePromotionChoice("RO"));
    }

    @FXML
    protected void handlePromotionChoice(String type) {
        if (onConfirm != null) {
            onConfirm.accept(type);
        }
        Stage stage = (Stage) choiceQueen.getScene().getWindow();
        stage.close();
    }
}