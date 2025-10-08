module org.example.demo1 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;


    opens org.example.demo1 to javafx.fxml;
    exports org.example.demo1;
    exports org.example.demo1.models.sharedData;
    exports org.example.demo1.models.user;
    exports org.example.demo1.models.quiz;
    exports org.example.demo1.controllers;
    opens org.example.demo1.controllers to javafx.fxml;
}