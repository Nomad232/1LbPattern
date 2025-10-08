package org.example.demo1.models.factory.window;

import javafx.stage.Stage;
import org.example.demo1.models.sharedData.SharedData;

public interface Window {
    void show(Stage stage);
    void show(Stage stage, SharedData sharedData);
    void close();
    final String CSS_PATH = "css/styles.css";
}
