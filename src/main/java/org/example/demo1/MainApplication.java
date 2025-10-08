package org.example.demo1;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.demo1.models.factory.window.LoginWindowFactory;
import org.example.demo1.models.factory.window.Window;
import org.example.demo1.models.factory.window.WindowFactory;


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