package org.example.demo1.models.factory.window;

import org.example.demo1.windows.QuizWindow;

public class QuizWindowFactory extends WindowFactory{
    @Override
    public Window createWindow() {
        return new QuizWindow();
    }
}
