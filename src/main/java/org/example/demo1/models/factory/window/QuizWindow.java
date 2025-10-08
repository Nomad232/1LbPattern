package org.example.demo1.windows;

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
import org.example.demo1.models.factory.window.Window;
import org.example.demo1.models.quiz.History;
import org.example.demo1.models.quiz.Quiz;
import org.example.demo1.models.sharedData.SharedData;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class QuizWindow implements Window {

    private Stage quizStage;

    @Override
    public void show(Stage stage, SharedData sharedData) {
        // Этот метод можно оставить пустым или использовать как универсальную точку входа
        // Например, показывать "Змішану" викторину
        showMixedQuiz(sharedData);
    }

    public void show(String quizName, SharedData sharedData) {
        Quiz quiz = sharedData.getQuiz();
        List<String> questions = quiz.getQuestionNamesForQuiz(quizName);
        List<Map<String, Boolean>> options = new ArrayList<>(20);
        List<Map<String, Boolean>> userAnswers = new ArrayList<>();
        AtomicInteger userPoints = new AtomicInteger();

        for (String question : questions) {
            Map<String, Boolean> opts = quiz.getOptionsForQuestion(quizName, question);
            options.add(opts);

            Map<String, Boolean> answerMap = new HashMap<>();
            for (String opt : opts.keySet()) {
                answerMap.put(opt, false);
            }
            userAnswers.add(answerMap);
        }

        quizStage = new Stage();
        quizStage.initModality(Modality.APPLICATION_MODAL);
        quizStage.setTitle("Вікторина: " + quizName);

        List<BorderPane> roots = new ArrayList<>();
        List<Scene> scenes = new ArrayList<>();

        for (String question : questions) {
            BorderPane root = new BorderPane();
            root.setPadding(new Insets(10));
            roots.add(root);
        }

        for (BorderPane root : roots) {
            Scene scene = new Scene(root, 400, 300);
            scene.getStylesheets().add(Objects.requireNonNull(
                    MainApplication.class.getResource("css/styles.css")).toExternalForm());
            scenes.add(scene);
        }

        if (!scenes.isEmpty()) quizStage.setScene(scenes.getFirst());

        for (int index = 0; index < roots.size(); index++) {
            BorderPane root = roots.get(index);
            String questionText = questions.get(index);

            Label label = new Label(questionText);
            Button btn = new Button("Перевірити");
            int nextIndex = (index != roots.size() - 1) ? index + 1 : index;
            int finalIndex = index;

            btn.setOnAction(action -> {
                Map<String, Boolean> correct = options.get(finalIndex);
                Map<String, Boolean> userOpt = userAnswers.get(finalIndex);

                if (correct.equals(userOpt)) {
                    showAlert(Alert.AlertType.CONFIRMATION, "Успіх!", "Правильно!");
                    userPoints.getAndIncrement();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Невірно!", "Не вірний вибір!");
                }

                if (finalIndex == roots.size() - 1) {
                    showAlert(Alert.AlertType.CONFIRMATION, "Підрахунок",
                            "Кількість балів: " + userPoints);
                    DbQueries db = new DbQueries(DbConnection.getConnection());
                    db.insertToHistory(new History(sharedData.getUser().getLogin(),
                            quizName, userPoints.get(), LocalDateTime.now()));
                    quizStage.close();
                } else {
                    quizStage.setScene(scenes.get(nextIndex));
                }
            });

            VBox optionBox = new VBox(10);
            Map<String, Boolean> currentAnswers = userAnswers.get(index);
            ToggleGroup group = new ToggleGroup();

            if (quiz.hasMultipleCorrectAnswers(quizName, questionText)) {
                for (String optText : currentAnswers.keySet()) {
                    CheckBox cb = new CheckBox(optText);
                    cb.setSelected(currentAnswers.get(optText));
                    cb.selectedProperty().addListener((obs, oldVal, newVal) ->
                            currentAnswers.put(optText, newVal));
                    optionBox.getChildren().add(cb);
                }
            } else {
                for (String optText : currentAnswers.keySet()) {
                    RadioButton rb = new RadioButton(optText);
                    rb.setToggleGroup(group);
                    rb.setSelected(currentAnswers.get(optText));
                    rb.selectedProperty().addListener((obs, oldVal, newVal) -> {
                        currentAnswers.replaceAll((k, v) -> false);
                        currentAnswers.put(optText, newVal);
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

    public void showMixedQuiz(SharedData sharedData) {
        Quiz quiz = sharedData.getQuiz();
        List<String> quizNames = quiz.getQuizNames();

        // Собрать все вопросы
        List<String> allQuestions = new ArrayList<>();
        Map<String, String> questionToQuiz = new HashMap<>();
        for (String qz : quizNames) {
            for (String q : quiz.getQuestionNamesForQuiz(qz)) {
                allQuestions.add(q);
                questionToQuiz.put(q, qz);
            }
        }

        Collections.shuffle(allQuestions);
        if (allQuestions.size() > 20) allQuestions = allQuestions.subList(0, 20);

        List<Map<String, Boolean>> options = new ArrayList<>();
        List<Map<String, Boolean>> userAnswers = new ArrayList<>();
        AtomicInteger userPoints = new AtomicInteger();

        for (String question : allQuestions) {
            String qz = questionToQuiz.get(question);
            Map<String, Boolean> opts = quiz.getOptionsForQuestion(qz, question);
            options.add(opts);

            Map<String, Boolean> ans = new HashMap<>();
            for (String o : opts.keySet()) ans.put(o, false);
            userAnswers.add(ans);
        }

        quizStage = new Stage();
        quizStage.initModality(Modality.APPLICATION_MODAL);
        quizStage.setTitle("Змішана вікторина");

        List<BorderPane> roots = new ArrayList<>();
        List<Scene> scenes = new ArrayList<>();

        for (String q : allQuestions) {
            BorderPane root = new BorderPane();
            root.setPadding(new Insets(10));
            roots.add(root);
        }

        for (BorderPane root : roots) {
            Scene scene = new Scene(root, 400, 300);
            scene.getStylesheets().add(Objects.requireNonNull(
                    MainApplication.class.getResource("css/styles.css")).toExternalForm());
            scenes.add(scene);
        }

        if (!scenes.isEmpty()) quizStage.setScene(scenes.getFirst());

        for (int i = 0; i < roots.size(); i++) {
            BorderPane root = roots.get(i);
            String question = allQuestions.get(i);
            String qz = questionToQuiz.get(question);

            Label label = new Label("[" + qz + "] " + question);
            Button btn = new Button("Перевірити");

            int next = (i != roots.size() - 1) ? i + 1 : i;
            int finalI = i;

            btn.setOnAction(action -> {
                if (options.get(finalI).equals(userAnswers.get(finalI))) {
                    showAlert(Alert.AlertType.CONFIRMATION, "Успіх!", "Правильно!");
                    userPoints.incrementAndGet();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Невірно!", "Не вірний вибір!");
                }

                if (finalI == roots.size() - 1) {
                    showAlert(Alert.AlertType.CONFIRMATION, "Підрахунок",
                            "Кількість балів: " + userPoints);
                    DbQueries db = new DbQueries(DbConnection.getConnection());
                    db.insertToHistory(new History(sharedData.getUser().getLogin(),
                            "Змішана викторина", userPoints.get(), LocalDateTime.now()));
                    quizStage.close();
                } else {
                    quizStage.setScene(scenes.get(next));
                }
            });

            VBox optionBox = new VBox(10);
            ToggleGroup group = new ToggleGroup();
            Map<String, Boolean> ans = userAnswers.get(i);

            if (quiz.hasMultipleCorrectAnswers(qz, question)) {
                for (String opt : ans.keySet()) {
                    CheckBox cb = new CheckBox(opt);
                    cb.selectedProperty().addListener((obs, oldVal, newVal) ->
                            ans.put(opt, newVal));
                    optionBox.getChildren().add(cb);
                }
            } else {
                for (String opt : ans.keySet()) {
                    RadioButton rb = new RadioButton(opt);
                    rb.setToggleGroup(group);
                    rb.selectedProperty().addListener((obs, oldVal, newVal) -> {
                        ans.replaceAll((k, v) -> false);
                        ans.put(opt, newVal);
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

    @Override
    public void close() {
        if (quizStage != null) quizStage.close();
    }

    private void showAlert(Alert.AlertType type, String title, String text) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.showAndWait();
    }
}
