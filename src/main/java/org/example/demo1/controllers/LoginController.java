package org.example.demo1.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.demo1.MainApplication;
import org.example.demo1.models.db.DbConnection;
import org.example.demo1.models.db.DbQueries;
import org.example.demo1.models.sharedData.SharedData;
import org.example.demo1.models.user.User;
import org.example.demo1.models.validation.Validation;

import java.util.Objects;

public class LoginController extends BaseController {
    @FXML
    private TextField loginField;

    @FXML
    private PasswordField passwordField;

    public LoginController(SharedData sharedData) {
        super(sharedData);
    }

    @FXML
    protected void onCompleteButtonClick() {
        DbQueries db = new DbQueries(DbConnection.getConnection());
        String login = loginField.getText();
        String password = passwordField.getText();

        if (!Validation.checkLogin(login)) {
            showAlert(Alert.AlertType.ERROR, "Помилка", "Логін некоректний!");
        } else if (!Validation.checkPassword(password)) {
            showAlert(Alert.AlertType.ERROR, "Помилка", "Пароль некоректний або меньше 8 символів!");
        } else if (!db.isUserExist(login)) {
            showAlert(Alert.AlertType.ERROR, "Помилка", "Користувача не знайдено!");
        } else if (!db.isPasswordValid(login, password)) {
            showAlert(Alert.AlertType.ERROR, "Помилка", "Пароль не співпадає!");
        } else {
            showAlert(Alert.AlertType.CONFIRMATION, "Успіх", "Вхід успішний!");

            User newUser = db.getUser(login);
            if (newUser != null) {
                sharedData.setUser(new User(login, password, newUser.getDate()));
            }

            try {
                FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("views/main-view.fxml"));
                loader.setController(new MainController(sharedData));
                Stage stage = (Stage) loginField.getScene().getWindow();
                stage.setHeight(500);
                stage.setWidth(700);
                Scene scene = new Scene(loader.load());
                scene.getStylesheets().add(Objects.requireNonNull(MainApplication.class.
                        getResource("css/styles.css")).toExternalForm());
                stage.setScene(scene);
                stage.setTitle("Головне вікно");
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    protected void onRegButtonClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/demo1/views/reg-view.fxml"));
            loader.setController(new RegController(sharedData));
            Stage stage = (Stage) loginField.getScene().getWindow();
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(Objects.requireNonNull(MainApplication.class.
                    getResource("css/styles.css")).toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Реєстрація");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}