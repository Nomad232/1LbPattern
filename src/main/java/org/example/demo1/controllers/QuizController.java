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
import org.example.demo1.windows.QuizWindow;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class QuizController extends BaseController {
    @FXML
    private VBox list;

    public QuizController(SharedData sharedData) {
        super(sharedData);
    }

    @FXML
    public void initialize() {
        List<String> quizNames = sharedData.getQuiz().getQuizNames();
        addButtons(quizNames);
    }

    private void addButtons(Collection<String> names) {
        QuizWindow window = new QuizWindow();


        Button rndButton = new Button("Змішана вікторина");
        rndButton.setOnAction(action -> window.showMixedQuiz(sharedData));
        rndButton.setMaxWidth(Double.MAX_VALUE);
        list.getChildren().add(rndButton);

        for (String name : names) {
            System.out.println(name);
            Button button = new Button(name);
            button.setOnAction(action -> window.show(name ,sharedData));
            button.setMaxWidth(Double.MAX_VALUE);
            list.getChildren().add(button);
        }
    }
}
