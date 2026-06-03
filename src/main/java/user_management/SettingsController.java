package user_management;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Button;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.collections.FXCollections;

import java.awt.event.ActionEvent;
import java.io.IOException;

import org.json.JSONArray;
import org.json.JSONObject;
import user_management.UserManagementStatistics;

import java.nio.file.Files;
import java.nio.file.Paths;


public class SettingsController {

    @FXML Button cancelButton;

    @FXML CheckBox useHelpers;
    @FXML CheckBox useChrono;
    @FXML CheckBox tabletMode;
    @FXML CheckBox funnyMode;
    @FXML CheckBox randomizeWhitePlayer;


    private JSONObject jsonSettings = new JSONObject();

    @FXML
    protected void initialize(){
        loadJson();
    }


    /**
     * Loads json data
     */
    protected void loadJson(){
        try {
            String content = new String(
                    Files.readAllBytes(
                            Paths.get("src/main/databases/settings.json")));
            jsonSettings = new JSONObject(content);

        }catch (IOException e){
            e.getStackTrace();
        }

        if (jsonSettings.getBoolean("useHelpers")){
            useHelpers.setSelected(true);
        }
        if (jsonSettings.getBoolean("useChrono")){
            useChrono.setSelected(true);
        }
        if (jsonSettings.getBoolean("tabletMode")){
            tabletMode.setSelected(true);
        }
        if (jsonSettings.getBoolean("funnyMode")){
            funnyMode.setSelected(true);
        }
        if (jsonSettings.getBoolean("randomizeWhitePlayer")){
            randomizeWhitePlayer.setSelected(true);
        }
    }

    @FXML
    protected void handleSubmit(){

        boolean helper = useHelpers.isSelected();
        boolean chrono= useChrono.isSelected();
        boolean tablet = tabletMode.isSelected();
        boolean funny = funnyMode.isSelected();
        boolean randomize = randomizeWhitePlayer.isSelected();

        jsonSettings.put("useHelpers", helper);
        jsonSettings.put("useChrono", chrono);
        jsonSettings.put("tabletMode", tablet);
        jsonSettings.put("funnyMode", funny);
        jsonSettings.put("randomizeWhitePlayer", randomize);

        try {
            Files.write(Paths.get("src/main/databases/settings.json"), jsonSettings.toString(4).getBytes());
        }catch (IOException e){
            e.printStackTrace();
        }

        handleCancel();

    }

    @FXML
    protected void handleCancel(){
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

}
