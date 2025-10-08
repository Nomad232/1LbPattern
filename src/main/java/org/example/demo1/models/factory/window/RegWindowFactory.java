package org.example.demo1.models.factory.window;

public class RegWindowFactory extends WindowFactory{
    @Override
    public Window createWindow() {
        return new RegWindow();
    }
}
