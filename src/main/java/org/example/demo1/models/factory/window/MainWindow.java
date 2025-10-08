package org.example.demo1.models.factory.window;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.demo1.MainApplication;
import org.example.demo1.controllers.MainController;
import org.example.demo1.models.quiz.Quiz;
import org.example.demo1.models.sharedData.SharedData;
import org.example.demo1.models.user.User;

import java.io.IOException;
import java.util.Objects;

public class MainWindow implements Window {
    private Stage stage = new Stage();

    @Override
    public void show(Stage stage, SharedData sharedData) {
        this.stage = stage;
        FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("views/main-view.fxml"));
        loader.setController(new MainController(sharedData));
        stage.setHeight(500);
        stage.setWidth(700);
        Scene scene = null;
        try {
            scene = new Scene(loader.load());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        scene.getStylesheets().add(Objects.requireNonNull(MainApplication.class.
                getResource(CSS_PATH)).toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Головне вікно");
        stage.show();
    }

    @Override
    public void close() {
        stage.close();
    }
}
