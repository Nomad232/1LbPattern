package org.example.demo1;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.demo1.models.db.DbConnection;
import org.example.demo1.models.db.DbQueries;
import org.example.demo1.models.factory.window.LoginWindowFactory;
import org.example.demo1.models.factory.window.Window;
import org.example.demo1.models.factory.window.WindowFactory;
import org.example.demo1.models.sharedData.SharedData;
import org.example.demo1.models.user.User;


public class MainApplication extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        DbQueries db = new DbQueries(DbConnection.getConnection());

        WindowFactory factory = new LoginWindowFactory();
        Window loginWindow = factory.createWindow();
        loginWindow.show(new Stage(), new SharedData(db.getQuiz(), new User()));
    }

    public static void main(String[] args) {
        launch();
    }
}