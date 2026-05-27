package user_management;

import javafx.fxml.FXML;

import javafx.scene.control.*;


public class UserManagementAddUser {
    @FXML private TextField usernameField;
    @FXML private Button confirmButton;
    @FXML private Button cancelButton;
    @FXML private Label errorLabel;

    @FXML
    protected void handleCancel(){

        errorLabel.setText("Cancel button pressed");
    }

    @FXML
    protected void handleConfirm(){

        errorLabel.setText("confirm button pressed");
    }
}
