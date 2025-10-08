package org.example.demo1.models.factory.window;

public class UtilWindowFactory extends WindowFactory {
    @Override
    public Window createWindow() {
        return new UtilWindow();
    }
}
