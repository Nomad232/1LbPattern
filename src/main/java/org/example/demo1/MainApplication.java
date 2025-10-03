package org.example.demo1;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.demo1.controllers.LoginController;
import org.example.demo1.models.db.DbConnection;
import org.example.demo1.models.db.DbQueries;
import org.example.demo1.models.quiz.Quiz;
import org.example.demo1.models.sharedData.SharedData;
import org.example.demo1.models.user.User;
import org.example.demo1.models.util.ColorLogger;

import java.util.Objects;

public class MainApplication extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        DbQueries db = new DbQueries(DbConnection.getConnection());
        Quiz quiz = db.getQuiz();
        ColorLogger.info(quiz.toString());

        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("views/login-view.fxml"));
        fxmlLoader.setController(new LoginController(new SharedData(quiz, new User())));
        stage.setWidth(250);
        stage.setHeight(300);
        Scene scene = new Scene(fxmlLoader.load());
        scene.getStylesheets().add(Objects.requireNonNull(MainApplication.class.
                getResource("css/styles.css")).toExternalForm());
        stage.setTitle("Вхід");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}