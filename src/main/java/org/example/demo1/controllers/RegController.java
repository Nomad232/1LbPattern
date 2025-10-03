package org.example.demo1.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.demo1.MainApplication;
import org.example.demo1.models.db.DbConnection;
import org.example.demo1.models.db.DbQueries;
import org.example.demo1.models.sharedData.SharedData;
import org.example.demo1.models.user.User;
import org.example.demo1.models.validation.Validation;

import java.time.LocalDate;
import java.util.Objects;

public class RegController extends BaseController {

    @FXML
    private TextField loginField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private DatePicker datePicker;

    public RegController(SharedData sharedData) {
        super(sharedData);
    }

    @FXML
    protected void onCompleteButtonClick() {
        DbQueries db = new DbQueries(DbConnection.getConnection());
        String login = loginField.getText();
        String password = passwordField.getText();
        LocalDate date = datePicker.getValue();

        if (date == null) {
            showAlert(Alert.AlertType.ERROR, "Помилка", "Дата не выбрана или введена неправильно!");
        } else if (!Validation.checkBirthday(date)) {
            showAlert(Alert.AlertType.ERROR, "Помилка", "Некоректна дата!");
        } else if (!Validation.checkLogin(login)) {
            showAlert(Alert.AlertType.ERROR, "Помилка", "Логін некоректний!");
        } else if (db.isUserExist(login)) {
            showAlert(Alert.AlertType.ERROR, "Помилка", "Такий логін зайнятий!");
        } else if (!Validation.checkPassword(password)) {
            showAlert(Alert.AlertType.ERROR, "Помилка", "Пароль некоректний або меньше 8 символів!");
        } else {
            showAlert(Alert.AlertType.CONFIRMATION, "Успіх", "Зареєстровано!");

            User newUser = new User(login, password, date);
            sharedData.setUser(newUser);
            db.insertUser(newUser);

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
                stage.setTitle("Вікторина");
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    protected void onLogButtonClick() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("views/login-view.fxml"));
            loader.setController(new LoginController(sharedData));
            Stage stage = (Stage) loginField.getScene().getWindow();
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(Objects.requireNonNull(MainApplication.class.
                    getResource("css/styles.css")).toExternalForm());
            stage.setTitle("Вхід");
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
