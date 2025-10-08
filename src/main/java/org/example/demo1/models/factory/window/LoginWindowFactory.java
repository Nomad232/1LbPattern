package org.example.demo1.models.factory.window;

public class LoginWindowFactory extends WindowFactory{

    @Override
    public Window createWindow() {
        return new LoginWindow();
    }
}
