package org.example.demo1.controllers;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.demo1.models.db.DbConnection;
import org.example.demo1.models.db.DbQueries;
import org.example.demo1.models.quiz.Quiz;
import org.example.demo1.models.sharedData.SharedData;

import java.util.List;
import java.util.Map;

public class UtilController extends BaseController {
    @FXML
    private TableView<String> tableView;
    @FXML
    private HBox hBox;

    private final ObservableList<String> observableQuizList;
    private final ObservableList<String> observableQuestionsList;
    private final ObservableMap<String, Boolean> observableAnswersMap;

    public UtilController(SharedData sharedData) {
        super(sharedData);
        observableQuizList = FXCollections.observableArrayList();
        observableQuestionsList = FXCollections.observableArrayList();
        observableAnswersMap = FXCollections.observableHashMap();
    }

    @FXML
    public void initialize() {
        updateQuiz();
        setQuizList();
        setQuizHbox();
    }

    public void updateQuiz() {
        DbQueries db = new DbQueries(DbConnection.getConnection());
        Quiz quiz = db.getQuiz();

        if (!observableQuizList.isEmpty()) {
            observableQuizList.clear();
        }

        observableQuizList.addAll(quiz.getQuizNames());
    }

    public void updateQuestions(String quizName) {
        DbQueries db = new DbQueries(DbConnection.getConnection());
        Quiz quiz = db.getQuiz();

        if (!observableQuestionsList.isEmpty()) {
            observableQuestionsList.clear();
        }

        observableQuestionsList.addAll(quiz.getQuestionNamesForQuiz(quizName));
    }

    public void updateAnswers(String quizName, String questionName) {
        DbQueries db = new DbQueries(DbConnection.getConnection());
        Quiz quiz = db.getQuiz();

        if (!observableAnswersMap.isEmpty()) {
            observableAnswersMap.clear();
        }

        observableAnswersMap.putAll(quiz.getOptionsForQuestion(quizName, questionName));
    }

    private void setQuizList() {
        // Колонка с нумерацией
        TableColumn<String, Number> numberColumn = new TableColumn<>("№");
        numberColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(tableView.getItems().indexOf(cellData.getValue()) + 1)
        );
        numberColumn.setPrefWidth(50);

        // Колонка с названием викторины
        TableColumn<String, String> nameColumn = new TableColumn<>("Назва");
        nameColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue())
        );
        nameColumn.setPrefWidth(250);

        // Добавляем колонки в таблицу
        tableView.getColumns().setAll(numberColumn, nameColumn);

        // Данные
        tableView.setItems(observableQuizList);
    }

    private void setQuestionList() {
        // Колонка с нумерацией
        TableColumn<String, Number> numberColumn = new TableColumn<>("№");
        numberColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(tableView.getItems().indexOf(cellData.getValue()) + 1)
        );
        numberColumn.setPrefWidth(50);

        // Колонка с названием викторины
        TableColumn<String, String> nameColumn = new TableColumn<>("Назва");
        nameColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue())
        );
        nameColumn.setPrefWidth(250);

        // Добавляем колонки в таблицу
        tableView.getColumns().setAll(numberColumn, nameColumn);

        // Данные
        tableView.setItems(observableQuestionsList);
    }

    private void setAnswerList() {
        // TableView<String> tableView
        tableView.setItems(FXCollections.observableArrayList(observableAnswersMap.keySet()));

        // Колонка с номером
        TableColumn<String, Number> numberColumn = new TableColumn<>("№");
        numberColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(tableView.getItems().indexOf(cellData.getValue()) + 1)
        );
        numberColumn.setPrefWidth(50);

        // Колонка с названием ответа
        TableColumn<String, String> nameColumn = new TableColumn<>("Назва");
        nameColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue())
        );
        nameColumn.setPrefWidth(250);

        // Колонка True/False
        TableColumn<String, Boolean> booleanColumn = new TableColumn<>("Правильна відповідь?");
        booleanColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(observableAnswersMap.get(cellData.getValue()))
        );
        booleanColumn.setPrefWidth(150);

        // Добавляем колонки
        tableView.getColumns().setAll(numberColumn, nameColumn, booleanColumn);
    }

    private void setQuizHbox() {
        DbQueries db = new DbQueries(DbConnection.getConnection());

        // Кнопки
        Button addButton = new Button("Додати вікторину");
        Button editButton = new Button("Редагувати назву");
        Button deleteButton = new Button("Видалити вікторину");
        Button questionsButton = new Button("Перейти к запитанням");

        // Обработчики

        deleteButton.setOnAction(e -> {
            String selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                db.deleteQuiz(selected);
                updateQuiz();
            }
        });

        addButton.setOnAction(e -> {
            showAddModalQuiz();
        });

        editButton.setOnAction(e -> {
            String selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showEditModalQuiz();
            }
        });
        questionsButton.setOnAction(e -> {
            String selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                updateQuestions(selected);
                setQuestionList();
                setQuestionHbox(selected);
            }
        });


        // Добавляем в HBox
        hBox.getChildren().setAll(addButton, deleteButton, editButton, questionsButton);
    }

    private void setQuestionHbox(String quizName) {
        DbQueries db = new DbQueries(DbConnection.getConnection());

        // Кнопки
        Button returnButton = new Button("<- Повернутися");
        Button addButton = new Button("Додати питання");
        Button editButton = new Button("Редагувати назву");
        Button deleteButton = new Button("Видалити питання");
        Button answerButton = new Button("Перейти к відповідям");

        // Обработчики
        returnButton.setOnAction(e -> {
            updateQuiz();
            setQuizList();
            setQuizHbox();
        });

        deleteButton.setOnAction(e -> {
            String selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                db.deleteQuestion(quizName, selected);
                updateQuestions(quizName);
            }
        });

        addButton.setOnAction(e -> {
            showAddModalQuestion(quizName);
        });

        editButton.setOnAction(e -> {
            String selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showEditModalQuestion(quizName);
            }
        });
        answerButton.setOnAction(e -> {
            String selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                updateAnswers(quizName, selected);
                setAnswerList();
                setAnswerHbox(quizName, selected);
            }
        });


        // Добавляем в HBox
        hBox.getChildren().setAll(returnButton, addButton, deleteButton, editButton, answerButton);
    }

    private void setAnswerHbox(String quizName, String questionName) {
        DbQueries db = new DbQueries(DbConnection.getConnection());

        // Кнопки
        Button returnButton = new Button("<- Повернутися");
        Button addButton = new Button("Додати відповідь");
        Button editButton = new Button("Редагувати відповідь");
        Button deleteButton = new Button("Видалити відповідь");

        // Обработчики
        returnButton.setOnAction(e -> {
            updateQuestions(quizName);
            setQuestionList();
            setQuestionHbox(quizName);
        });

        deleteButton.setOnAction(e -> {
            String selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                db.deleteAnswer(quizName, questionName, selected);
                updateAnswers(quizName, questionName);
                setAnswerList();
            }
        });

        addButton.setOnAction(e -> {
            showAddModalAnswer(quizName, questionName);
        });

        editButton.setOnAction(e -> {
            String selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showEditModalAnswer(quizName, questionName);
            }
        });

        // Добавляем в HBox
        hBox.getChildren().setAll(returnButton, addButton, deleteButton, editButton);
    }

    private void showAddModalQuiz() {
        DbQueries db = new DbQueries(DbConnection.getConnection());
        Stage stage = new Stage();
        stage.setTitle("Додати вікторину");

        // Создаём элементы
        Label label = new Label("Введіть назву викторини:");
        TextField textField = new TextField();
        Button addQuizButton = new Button("Додати");

        // Обработчик кнопки "Додати"
        addQuizButton.setOnAction(ev -> {
            String quizName = textField.getText().trim();
            if (!quizName.isEmpty()) {
                db.insertQuiz(textField.getText());
                stage.close(); // закрываем окно
                updateQuiz();
            }
        });

        // Размещаем элементы в VBox
        VBox root = new VBox(10, label, textField, addQuizButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(10));

        // Создаём сцену и показываем окно
        Scene scene = new Scene(root, 300, 150);
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL); // блокируем родительское окно
        stage.showAndWait();
    }

    private void showAddModalQuestion(String quizName) {
        DbQueries db = new DbQueries(DbConnection.getConnection());
        Stage stage = new Stage();
        stage.setTitle("Додати питання");

        // Создаём элементы
        Label label = new Label("Введіть назву питання:");
        TextField textField = new TextField();
        Button addQuizButton = new Button("Додати");

        // Обработчик кнопки "Додати"
        addQuizButton.setOnAction(ev -> {
            String question = textField.getText().trim();
            if (!question.isEmpty()) {
                db.insertQuestion(quizName, textField.getText());
                stage.close(); // закрываем окно
                updateQuestions(quizName);
            }
        });

        // Размещаем элементы в VBox
        VBox root = new VBox(10, label, textField, addQuizButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(10));

        // Создаём сцену и показываем окно
        Scene scene = new Scene(root, 300, 150);
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL); // блокируем родительское окно
        stage.showAndWait();
    }

    private void showEditModalQuiz() {
        DbQueries db = new DbQueries(DbConnection.getConnection());

        Stage stage = new Stage();
        stage.setTitle("Редагувати вікторину");

        // Создаём элементы
        Label label = new Label("Введіть нову назву вікторини:");
        TextField textField = new TextField();
        Button addQuizButton = new Button("Редагувати");

        String selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            textField.setText(selected);
        } else stage.close();

        // Обработчик кнопки "Редагувати"
        addQuizButton.setOnAction(ev -> {
            String quizName = textField.getText().trim();
            if (!quizName.isEmpty()) {
                db.updateQuiz(selected, quizName);
                stage.close(); // закрываем окно
                updateQuiz();
            }
        });

        // Размещаем элементы в VBox
        VBox root = new VBox(10, label, textField, addQuizButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(10));

        // Создаём сцену и показываем окно
        Scene scene = new Scene(root, 300, 150);
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL); // блокируем родительское окно
        stage.showAndWait();
    }

    private void showEditModalQuestion(String quizName) {
        DbQueries db = new DbQueries(DbConnection.getConnection());
        Stage stage = new Stage();
        stage.setTitle("Редагувати питання");

        // Создаём элементы
        Label label = new Label("Введіть нову назву питання:");
        TextField textField = new TextField();
        Button addQuizButton = new Button("Змінити");

        String selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            textField.setText(selected);
        } else stage.close();

        // Обработчик кнопки "Змінити"
        addQuizButton.setOnAction(ev -> {
            String question = textField.getText().trim();
            if (!question.isEmpty()) {
                db.updateQuestion(quizName, selected, textField.getText());
                stage.close(); // закрываем окно
                updateQuestions(quizName);
            }
        });

        // Размещаем элементы в VBox
        VBox root = new VBox(10, label, textField, addQuizButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(10));

        // Создаём сцену и показываем окно
        Scene scene = new Scene(root, 300, 150);
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL); // блокируем родительское окно
        stage.showAndWait();
    }

    private void showAddModalAnswer(String quizName, String questionName) {
        DbQueries db = new DbQueries(DbConnection.getConnection());
        Stage stage = new Stage();
        stage.setTitle("Додати відповідь");

        // Создаём элементы
        Label label = new Label("Введіть назву відповіді:");
        TextField textField = new TextField();
        CheckBox checkBox = new CheckBox("Відповідь правильна?");
        Button addQuizButton = new Button("Додати");

        // Обработчик кнопки "Додати"
        addQuizButton.setOnAction(ev -> {
            String answer = textField.getText().trim();
            if (!answer.isEmpty()) {
                db.insertAnswer(quizName, questionName, answer, checkBox.isSelected());
                updateAnswers(quizName, questionName);
                setAnswerList();
                stage.close();
            }
        });

        // Размещаем элементы в VBox
        VBox root = new VBox(10, label, textField, checkBox, addQuizButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(10));

        // Создаём сцену и показываем окно
        Scene scene = new Scene(root, 300, 150);
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL); // блокируем родительское окно
        stage.showAndWait();
    }

    private void showEditModalAnswer(String quizName, String questionName) {
        DbQueries db = new DbQueries(DbConnection.getConnection());
        Stage stage = new Stage();
        stage.setTitle("Редагувати відповідь");

        // Создаём элементы
        Label label = new Label("Введіть нову назву відповіді:");
        TextField textField = new TextField();
        CheckBox checkBox = new CheckBox("Правильна відповідь?");
        Button addQuizButton = new Button("Змінити");

        String selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            textField.setText(selected);
            checkBox.setSelected(observableAnswersMap.get(selected));
        } else stage.close();

        // Обработчик кнопки "Змінити"
        addQuizButton.setOnAction(ev -> {
            String answer = textField.getText().trim();

            if (!answer.isEmpty()) {
                db.updateAnswer(quizName, questionName, selected, answer, checkBox.isSelected());
                stage.close(); // закрываем окно
                updateAnswers(quizName, questionName);
                setAnswerList();
            }
        });

        // Размещаем элементы в VBox
        VBox root = new VBox(10, label, textField, checkBox,addQuizButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(10));

        // Создаём сцену и показываем окно
        Scene scene = new Scene(root, 300, 150);
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL); // блокируем родительское окно
        stage.showAndWait();
    }
}
