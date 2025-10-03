package org.example.demo1.controllers;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.example.demo1.models.db.DbConnection;
import org.example.demo1.models.db.DbQueries;
import org.example.demo1.models.quiz.History;
import org.example.demo1.models.sharedData.SharedData;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;

public class HistoryController extends BaseController {
    @FXML
    private TableView<History> table;

    public HistoryController(SharedData sharedData) {
        super(sharedData);
    }

    @FXML
    public void initialize() {
        DbQueries db = new DbQueries(DbConnection.getConnection());
        addElementsToTable(db.getHistoryByLogin(sharedData.getUser().getLogin()));
    }

    private void addElementsToTable(Collection<History> history) {
        // Колонка с названием квиза
        TableColumn<History, String> quizColumn = new TableColumn<>("Назва вікторини");
        quizColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().quizName())
        );

        quizColumn.prefWidthProperty().bind(table.widthProperty().multiply(0.3));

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

        table.getColumns().addAll(quizColumn, pointsColumn, dateColumn);

        // Пример данных
        ObservableList<History> data = FXCollections.observableArrayList(history);

        table.setItems(data);
    }
}
