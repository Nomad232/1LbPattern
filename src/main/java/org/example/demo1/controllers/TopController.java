package org.example.demo1.controllers;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.demo1.MainApplication;
import org.example.demo1.models.db.DbConnection;
import org.example.demo1.models.db.DbQueries;
import org.example.demo1.models.quiz.History;
import org.example.demo1.models.sharedData.SharedData;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class TopController extends BaseController{
    @FXML
    private VBox list;


    public TopController(SharedData sharedData) {
        super(sharedData);
    }

    @FXML
    public void initialize(){
        List<String> quizNames = sharedData.getQuiz().getQuizNames();
        addButtons(quizNames);
    }

    private void addButtons(Collection<String> names) {
        for(String name : names){
            Button button = new Button(name);
            button.setOnAction(action -> openTopOfQuiz(name));
            button.setMaxWidth(Double.MAX_VALUE);
            list.getChildren().add(button);
        }
    }

    private void openTopOfQuiz(String quizName) {
        // Создаём новый Stage
        Stage quizStage = new Stage();
        quizStage.initModality(Modality.APPLICATION_MODAL); // блокирует родительское окно
        quizStage.setTitle("Вікторина: " + quizName);

        // Основной layout
        TableView<History> table = new TableView<>();

        TableColumn<History, String> quizColumn = new TableColumn<>("Назва вікторини");
        quizColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().quizName())
        );

        quizColumn.prefWidthProperty().bind(table.widthProperty().multiply(0.2));

        // Колонка с логинами
        TableColumn<History, String> loginColumn = new TableColumn<>("Користувач");
        loginColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().login())
        );

        loginColumn.prefWidthProperty().bind(table.widthProperty().multiply(0.2));

        // Колонка с очками
        TableColumn<History, Integer> pointsColumn = new TableColumn<>("Кількість балів");
        pointsColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().points())
        );

        pointsColumn.prefWidthProperty().bind(table.widthProperty().multiply(0.2));

        // Колонка с датой
        TableColumn<History, LocalDateTime> dateColumn = new TableColumn<>("Дата UTC +0");
        dateColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().date())
        );

        // форматировать вывод
        dateColumn.setCellFactory(col -> new TableCell<>() {
            private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : fmt.format(item));
            }
        });

        dateColumn.setMinWidth(150);
        dateColumn.prefWidthProperty().bind(table.widthProperty().multiply(0.5));

        table.getColumns().addAll(quizColumn, loginColumn, pointsColumn, dateColumn);

        // Пример данных
        DbQueries db = new DbQueries(DbConnection.getConnection());

        ObservableList<History> data = FXCollections.observableArrayList(db.getTopByQuiz(quizName));

        table.setItems(data);

        // Сцена
        Scene scene = new Scene(table,600,400);
        scene.getStylesheets().add(Objects.requireNonNull(MainApplication.class.
                getResource("css/styles.css")).toExternalForm());
        quizStage.setScene(scene);
        quizStage.showAndWait();
    }
}
