package org.example.demo1.controllers;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.demo1.MainApplication;
import org.example.demo1.models.db.DbConnection;
import org.example.demo1.models.db.DbQueries;
import org.example.demo1.models.quiz.History;
import org.example.demo1.models.quiz.Quiz;
import org.example.demo1.models.sharedData.SharedData;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ViktorinaController extends BaseController {
    @FXML
    private VBox list;

    public ViktorinaController(SharedData sharedData) {
        super(sharedData);
    }

    @FXML
    public void initialize() {
        List<String> quizNames = sharedData.getQuiz().getQuizNames();
        addButtons(quizNames);
    }

    private void addButtons(Collection<String> names) {
        Button rndButton = new Button("Змішана вікторина");
        rndButton.setOnAction(action -> openQuizWindow(names));
        rndButton.setMaxWidth(Double.MAX_VALUE);
        list.getChildren().add(rndButton);

        for (String name : names) {
            Button button = new Button(name);
            button.setOnAction(action -> openQuizWindow(name));
            button.setMaxWidth(Double.MAX_VALUE);
            list.getChildren().add(button);
        }
    }

    private void openQuizWindow(String quizName) {
        Quiz quiz = sharedData.getQuiz();
        List<String> questions = quiz.getQuestionNamesForQuiz(quizName);
        List<Map<String, Boolean>> options = new ArrayList<>(20);
        List<Map<String, Boolean>> userAnswers = new ArrayList<>();
        AtomicInteger userPoints = new AtomicInteger();

        for (String question : questions) {
            options.add(quiz.getOptionsForQuestion(quizName, question));
            Map<String, Boolean> answerMap = new HashMap<>();
            var opts = quiz.getOptionsForQuestion(quizName, question);
            for (String opt : opts.keySet()) {
                answerMap.put(opt, false);
            }
            userAnswers.add(answerMap);
        }

        // Создаём новый Stage
        Stage quizStage = new Stage();
        quizStage.initModality(Modality.APPLICATION_MODAL); // блокирует родительское окно
        quizStage.setTitle("Вікторина: " + quizName);

        // Основной layout
        List<BorderPane> roots = new ArrayList<>();
        List<Scene> scenes = new ArrayList<>();

        for (String question : questions) {
            BorderPane root = new BorderPane();
            root.setPadding(new Insets(10));
            roots.add(root);
        }
        // Сцена
        for (BorderPane root : roots) {
            Scene scene = new Scene(root, 300, 300);
            scene.getStylesheets().add(Objects.requireNonNull(MainApplication.class.
                    getResource("css/styles.css")).toExternalForm());
            scenes.add(scene);
        }
        if (!scenes.isEmpty()) {
            quizStage.setScene(scenes.getFirst());
        }

        // Инициализация
        int index = 0;
        for (BorderPane root : roots) {
            Label label = new Label(questions.get(index));
            Button btn = new Button("Перевірити");
            int nextIndexScene = (index != roots.size() - 1) ? index + 1 : index;
            int finalIndex = index;

            btn.setOnAction(action -> {
                var trueOpt = options.get(finalIndex);
                var useUpt = userAnswers.get(finalIndex);
                if (trueOpt.equals(useUpt)) {
                    showAlert(Alert.AlertType.CONFIRMATION, "Успіх!", "Правильно!");
                    userPoints.getAndIncrement();
                    if (finalIndex == roots.size() - 1) {
                        showAlert(Alert.AlertType.CONFIRMATION, "Підрахунок", "Кількість балів: " + userPoints);
                        // добавляем в историю
                        DbQueries db = new DbQueries(DbConnection.getConnection());
                        db.insertToHistory(new History(sharedData.getUser().getLogin(), quizName, userPoints.get(), LocalDateTime.now()));
                        quizStage.close();
                    }
                } else {
                    showAlert(Alert.AlertType.ERROR, "Невірно!", "Не вірний вибір!");
                    if (finalIndex == roots.size() - 1) {
                        showAlert(Alert.AlertType.CONFIRMATION, "Підрахунок", "Кількість балів: " + userPoints);
                        // добавляем в историю
                        DbQueries db = new DbQueries(DbConnection.getConnection());
                        db.insertToHistory(new History(sharedData.getUser().getLogin(), quizName, userPoints.get(), LocalDateTime.now()));
                        quizStage.close();
                    }
                }

                quizStage.setScene(scenes.get(nextIndexScene));
            });

            Map<String, Boolean> option = options.get(index);
            VBox optionBox = new VBox(option.size());
            Map<String, Boolean> currentAnswers = userAnswers.get(index);
            ToggleGroup group = new ToggleGroup();

            if (quiz.hasMultipleCorrectAnswers(quizName, questions.get(index))) {
                for (String optionText : currentAnswers.keySet()) {
                    CheckBox checkBox = new CheckBox(optionText);

                    // установить текущее значение
                    checkBox.setSelected(currentAnswers.get(optionText));

                    // привязать изменение CheckBox к Map
                    checkBox.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
                        currentAnswers.put(optionText, isNowSelected);
                    });

                    optionBox.getChildren().add(checkBox);
                }
            } else {
                for (String optionText : currentAnswers.keySet()) {
                    RadioButton rb = new RadioButton(optionText);
                    rb.setToggleGroup(group);
                    rb.setSelected(currentAnswers.get(optionText));

                    rb.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
                        // сброс всех значений
                        currentAnswers.replaceAll((k, v) -> false);
                        currentAnswers.put(optionText, isNowSelected);
                    });

                    optionBox.getChildren().add(rb);
                }
            }

            root.setCenter(optionBox);
            root.setTop(label);
            root.setBottom(btn);
            index++;
        }
        quizStage.showAndWait();
    }

    private void openQuizWindow(Collection<String> quizNames) {
        Quiz quiz = sharedData.getQuiz();

        // 1. Собираем все вопросы из всех викторин
        List<String> allQuestions = new ArrayList<>();
        Map<String, String> questionToQuizMap = new HashMap<>(); // чтобы знать, из какой викторины вопрос

        for (String quizName : quizNames) {
            List<String> questions = quiz.getQuestionNamesForQuiz(quizName);
            for (String q : questions) {
                allQuestions.add(q);
                questionToQuizMap.put(q, quizName);
            }
        }

        // 2. Перемешиваем и берём максимум 20
        Collections.shuffle(allQuestions);
        if (allQuestions.size() > 20) {
            allQuestions = allQuestions.subList(0, 20);
        }

        // 3. Создаём данные для вопросов
        List<Map<String, Boolean>> options = new ArrayList<>();
        List<Map<String, Boolean>> userAnswers = new ArrayList<>();
        AtomicInteger userPoints = new AtomicInteger();

        for (String question : allQuestions) {
            String quizName = questionToQuizMap.get(question);
            Map<String, Boolean> opts = quiz.getOptionsForQuestion(quizName, question);
            options.add(opts);

            Map<String, Boolean> answerMap = new HashMap<>();
            for (String opt : opts.keySet()) {
                answerMap.put(opt, false);
            }
            userAnswers.add(answerMap);
        }

        // 4. Создаём Stage и сцены
        Stage quizStage = new Stage();
        quizStage.initModality(Modality.APPLICATION_MODAL);
        quizStage.setTitle("Вікторина");

        List<BorderPane> roots = new ArrayList<>();
        List<Scene> scenes = new ArrayList<>();

        for (String question : allQuestions) {
            BorderPane root = new BorderPane();
            root.setPadding(new Insets(10));
            roots.add(root);
        }

        for (BorderPane root : roots) {
            Scene scene = new Scene(root, 400, 300);
            scene.getStylesheets().add(Objects.requireNonNull(MainApplication.class
                    .getResource("css/styles.css")).toExternalForm());
            scenes.add(scene);
        }

        if (!scenes.isEmpty()) {
            quizStage.setScene(scenes.get(0));
        }

        // 5. Инициализация вопросов
        for (int index = 0; index < roots.size(); index++) {
            BorderPane root = roots.get(index);
            String questionText = allQuestions.get(index);
            String quizName = questionToQuizMap.get(questionText);

            Label label = new Label("[" + quizName + "] " + questionText);
            Button btn = new Button("Перевірити");

            int nextIndexScene = (index != roots.size() - 1) ? index + 1 : index;
            int finalIndex = index;

            btn.setOnAction(action -> {
                Map<String, Boolean> trueOpts = options.get(finalIndex);
                Map<String, Boolean> userOpt = userAnswers.get(finalIndex);

                if (trueOpts.equals(userOpt)) {
                    showAlert(Alert.AlertType.CONFIRMATION, "Успіх!", "Правильно!");
                    userPoints.getAndIncrement();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Невірно!", "Не вірний вибір!");
                }

                // Если последний вопрос
                if (finalIndex == roots.size() - 1) {
                    showAlert(Alert.AlertType.CONFIRMATION, "Підрахунок",
                            "Кількість балів: " + userPoints);
                    DbQueries db = new DbQueries(DbConnection.getConnection());
                    db.insertToHistory(new History(sharedData.getUser().getLogin(),
                            "Змішана викторина", userPoints.get(), LocalDateTime.now()));
                    quizStage.close();
                } else {
                    quizStage.setScene(scenes.get(nextIndexScene));
                }
            });

            Map<String, Boolean> currentAnswers = userAnswers.get(index);
            VBox optionBox = new VBox(10);
            ToggleGroup group = new ToggleGroup();

            if (quiz.hasMultipleCorrectAnswers(quizName, questionText)) {
                for (String optionText : currentAnswers.keySet()) {
                    CheckBox checkBox = new CheckBox(optionText);
                    checkBox.setSelected(currentAnswers.get(optionText));
                    checkBox.selectedProperty().addListener((obs, oldVal, newVal) ->
                            currentAnswers.put(optionText, newVal));
                    optionBox.getChildren().add(checkBox);
                }
            } else {
                for (String optionText : currentAnswers.keySet()) {
                    RadioButton rb = new RadioButton(optionText);
                    rb.setToggleGroup(group);
                    rb.setSelected(currentAnswers.get(optionText));
                    rb.selectedProperty().addListener((obs, oldVal, newVal) -> {
                        currentAnswers.replaceAll((k, v) -> false);
                        currentAnswers.put(optionText, newVal);
                    });
                    optionBox.getChildren().add(rb);
                }
            }

            root.setTop(label);
            root.setCenter(optionBox);
            root.setBottom(btn);
        }

        quizStage.showAndWait();
    }


}
