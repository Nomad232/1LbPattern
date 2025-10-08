package org.example.demo1.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.demo1.models.db.DbConnection;
import org.example.demo1.models.db.DbQueries;
import org.example.demo1.models.sharedData.SharedData;
import org.example.demo1.models.user.DefaultUserBuilder;
import org.example.demo1.models.user.User;
import org.example.demo1.models.validation.Validation;

import java.time.LocalDate;

public class ProfileController extends BaseController {
    @FXML
    private TextField loginField;
    @FXML
    private PasswordField oldPasswordField;
    @FXML
    private PasswordField newPasswordField;
    @FXML
    private DatePicker datePicker;

    public ProfileController(SharedData sharedData) {
        super(sharedData);
    }

    @FXML
    public void initialize() {
        loginField.setText(sharedData.getUser().getLogin());
        datePicker.setValue(sharedData.getUser().getDate());
    }

    @FXML
    private void onSafeButton() {
        DbQueries db = new DbQueries(DbConnection.getConnection());
        String login = loginField.getText();
        String oldPassword = oldPasswordField.getText();
        String newPassword = newPasswordField.getText();
        LocalDate date = datePicker.getValue();

        if (date == null) {
            showAlert(Alert.AlertType.ERROR, "Помилка", "Дата не выбрана или введена неправильно!");

        } else if (!Validation.checkBirthday(date)) {
            showAlert(Alert.AlertType.ERROR, "Помилка", "Некоректна дата!");

        } else if (!oldPassword.equals(sharedData.getUser().getPassword())) {
            showAlert(Alert.AlertType.ERROR, "Помилка", "Пароль невірний!");

        } else {
            if (newPassword == null || newPassword.isEmpty()) {
                // Змінюємо тільки дату
                User newUser = new DefaultUserBuilder()
                        .login(login)
                        .password(sharedData.getUser().getPassword())
                        .date(date)
                        .build();
                if (db.insertUser(newUser)) {
                    sharedData.getUser().setDate(date);
                    showAlert(Alert.AlertType.INFORMATION, "Успіх", "Дата змінена!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Помилка", "Не вдалось зберегти");
                }
            } else if (!Validation.checkPassword(newPassword)) {
                showAlert(Alert.AlertType.ERROR, "Помилка", "Пароль некоректний або меньше 8 символів!");
            } else {
                // Змінюємо пароль та дату
                User newUser = new DefaultUserBuilder()
                        .login(login)
                        .password(newPassword)
                        .date(date)
                        .build();
                if (db.insertUser(newUser)) {
                    sharedData.getUser().setPassword(newPassword);
                    sharedData.getUser().setDate(date);
                    showAlert(Alert.AlertType.CONFIRMATION, "Успіх", "Збережено!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Помилка", "Не вдалось зберегти");
                }
            }
        }
    }
}
