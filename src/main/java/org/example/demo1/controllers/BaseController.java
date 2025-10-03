package org.example.demo1.controllers;

import javafx.scene.control.Alert;
import org.example.demo1.models.sharedData.SharedData;
import org.example.demo1.models.util.ColorLogger;

public abstract class BaseController {
    protected SharedData sharedData;

    public BaseController(SharedData sharedData) {
        this.sharedData = sharedData;
    }

    public SharedData getSharedData() {
        return sharedData;
    }

    public void setSharedData(SharedData sharedData) {
        this.sharedData = sharedData;
    }

    public void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();

        logToConsole(type, title, message);
    }

    private void logToConsole(Alert.AlertType type, String title, String message) {
        String logMsg = title + ": " + message;

        switch (type) {
            case INFORMATION -> ColorLogger.info(logMsg);
            case CONFIRMATION -> ColorLogger.success(logMsg);
            case WARNING ->  ColorLogger.warn(logMsg);
            case ERROR ->  ColorLogger.error(logMsg);
            default ->  ColorLogger.debug(logMsg);
        }
    }
}
