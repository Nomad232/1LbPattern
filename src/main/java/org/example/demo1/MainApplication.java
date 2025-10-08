package org.example.demo1;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.demo1.controllers.LoginController;
import org.example.demo1.models.db.DbConnection;
import org.example.demo1.models.db.DbQueries;
import org.example.demo1.models.factory.window.LoginWindowFactory;
import org.example.demo1.models.factory.window.Window;
import org.example.demo1.models.factory.window.WindowFactory;
import org.example.demo1.models.quiz.Quiz;
import org.example.demo1.models.sharedData.SharedData;
import org.example.demo1.models.user.User;
import org.example.demo1.models.util.ColorLogger;

import java.util.Objects;

public class MainApplication extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        WindowFactory factory = new LoginWindowFactory();
        Window loginWindow = factory.createWindow();
        loginWindow.show(new Stage());

    }

    public static void main(String[] args) {
        launch();
    }
}