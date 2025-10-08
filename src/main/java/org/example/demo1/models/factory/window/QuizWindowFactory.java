package org.example.demo1.models.factory.window;

public class QuizWindowFactory extends WindowFactory{
    @Override
    public Window createWindow() {
        return new QuizWindow();
    }
}
