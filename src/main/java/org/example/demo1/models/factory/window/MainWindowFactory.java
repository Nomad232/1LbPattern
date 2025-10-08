package org.example.demo1.models.factory.window;

public class MainWindowFactory extends WindowFactory{
    @Override
    public Window createWindow() {
        return new MainWindow();
    }
}
