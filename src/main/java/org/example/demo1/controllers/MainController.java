package org.example.demo1.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import org.example.demo1.MainApplication;
import org.example.demo1.models.db.DbConnection;
import org.example.demo1.models.db.DbQueries;
import org.example.demo1.models.factory.window.LoginWindowFactory;
import org.example.demo1.models.factory.window.WindowFactory;
import org.example.demo1.models.sharedData.SharedData;
import org.example.demo1.models.user.User;

import java.io.IOException;

public class MainController extends BaseController {
    @FXML
    private AnchorPane frameForPages;

    public MainController(SharedData sharedData) {
        super(sharedData);
    }

    @FXML
    private void onViktorinaMenuButton() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("views/pages/quiz-view.fxml"));
            loader.setController(new QuizController(sharedData));
            AnchorPane pane = loader.load();
            frameForPages.getChildren().setAll(pane);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onLogoutButton() throws IOException {
        DbQueries db = new DbQueries(DbConnection.getConnection());
        Stage stage = (Stage) frameForPages.getScene().getWindow();
        WindowFactory factory = new LoginWindowFactory();
        factory.createWindow().show(stage, new SharedData(db.getQuiz(), new User()));
    }

    @FXML
    private void onTopMenuButton() {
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
    private void onHistoryMenuButton() {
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
    private void onProfileMenuButton() {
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
