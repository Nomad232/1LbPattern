package org.example.demo1.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import org.example.demo1.MainApplication;
import org.example.demo1.models.db.DbConnection;
import org.example.demo1.models.db.DbQueries;
import org.example.demo1.models.quiz.Quiz;
import org.example.demo1.models.sharedData.SharedData;
import org.example.demo1.models.user.User;

import java.io.IOException;
import java.util.Objects;

public class MainController extends BaseController {
    @FXML
    private AnchorPane frameForPages;

    public MainController(SharedData sharedData) {
        super(sharedData);
    }

    @FXML
    private void onViktorinaMenuButton(){
        try {
            FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("views/pages/viktorina-view.fxml"));
            loader.setController(new ViktorinaController(sharedData));
            AnchorPane pane = loader.load();
            frameForPages.getChildren().setAll(pane);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onLogoutButton() throws IOException {
        DbQueries db = new DbQueries(DbConnection.getConnection());
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("views/login-view.fxml"));
        fxmlLoader.setController(new LoginController(new SharedData(db.getQuiz(), new User())));
        Stage stage =(Stage) frameForPages.getScene().getWindow();
        stage.setWidth(250);
        stage.setHeight(300);
        Scene scene = new Scene(fxmlLoader.load());
        scene.getStylesheets().add(Objects.requireNonNull(MainApplication.class.
                getResource("css/styles.css")).toExternalForm());
        stage.setTitle("Вхід");
        stage.setScene(scene);
        stage.show();
    };

    @FXML
    private void onTopMenuButton(){
        try {
            FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("views/pages/top-20-view.fxml"));
            loader.setController(new TopController(sharedData));
            AnchorPane pane = loader.load();
            frameForPages.getChildren().setAll(pane);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onHistoryMenuButton(){
        try {
            FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("views/pages/history-view.fxml"));
            loader.setController(new HistoryController(sharedData));
            AnchorPane pane = loader.load();
            frameForPages.getChildren().setAll(pane);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onProfileMenuButton(){
        try {
            FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("views/pages/profile-view.fxml"));
            loader.setController(new ProfileController(sharedData));
            AnchorPane pane = loader.load();
            frameForPages.getChildren().setAll(pane);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
