package org.example.demo1.models.sharedData;

import org.example.demo1.models.quiz.Quiz;
import org.example.demo1.models.user.User;

public class SharedData {
    private Quiz quiz;
    private User user;

    public SharedData(){
        quiz = new Quiz();
        user = new User();
    }

    public SharedData(Quiz quiz, User user) {
        this.quiz = quiz;
        this.user = user;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
