package org.example.demo1.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.example.demo1.models.factory.window.QuizWindow;
import org.example.demo1.models.sharedData.SharedData;
import java.util.*;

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
