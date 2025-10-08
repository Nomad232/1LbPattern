package org.example.demo1.models.factory.window;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.demo1.MainApplication;
import org.example.demo1.controllers.LoginController;
import org.example.demo1.controllers.UtilController;
import org.example.demo1.models.db.DbConnection;
import org.example.demo1.models.db.DbQueries;
import org.example.demo1.models.sharedData.SharedData;
import org.example.demo1.models.user.User;

import java.io.IOException;
import java.util.Objects;

public class LoginWindow implements Window {
    private Stage stage = new Stage();

    @Override
    public void show(Stage stage) {
        this.stage = stage;
        DbQueries db = new DbQueries(DbConnection.getConnection());

        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("views/login-view.fxml"));
        fxmlLoader.setController(new LoginController(new SharedData(db.getQuiz(), new User())));
        stage.setWidth(250);
        stage.setHeight(300);
        Scene scene = null;
        try {
            scene = new Scene(fxmlLoader.load());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        scene.getStylesheets().add(Objects.requireNonNull(MainApplication.class.
                getResource(CSS_PATH)).toExternalForm());
        stage.setTitle("Вхід");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void show(Stage stage, SharedData sharedData) {
        DbQueries db = new DbQueries(DbConnection.getConnection());

        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("views/util-view.fxml"));
        fxmlLoader.setController(new UtilController(sharedData));
        stage.setWidth(700);
        stage.setHeight(500);
        Scene scene = null;
        try {
            scene = new Scene(fxmlLoader.load());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        scene.getStylesheets().add(Objects.requireNonNull(MainApplication.class.
                getResource(CSS_PATH)).toExternalForm());
        stage.setTitle("Вхід");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void close() {
        stage.close();
    }
}
