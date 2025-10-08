package org.example.demo1;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.demo1.models.db.DbConnection;
import org.example.demo1.models.db.DbQueries;
import org.example.demo1.models.factory.window.UtilWindowFactory;
import org.example.demo1.models.factory.window.WindowFactory;
import org.example.demo1.models.quiz.Quiz;
import org.example.demo1.models.sharedData.SharedData;
import org.example.demo1.models.user.User;
import org.example.demo1.models.util.ColorLogger;

public class UtilApplication extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        DbQueries db = new DbQueries(DbConnection.getConnection());
        Quiz quiz = db.getQuiz();
        ColorLogger.info(quiz.toString());

        WindowFactory factory = new UtilWindowFactory();
        factory.createWindow().show(new Stage(), new SharedData(new Quiz(), new User()));
    }

    public static void main(String[] args) {
        launch();
    }
}