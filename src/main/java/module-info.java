module org.example.barobaro {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens org.example.barobaro to javafx.fxml;
    opens org.example.barobaro.controller to javafx.fxml;
    opens org.example.barobaro.model to javafx.base;

    // Открываем доступ к ресурсам
    opens org.example.barobaro.view to javafx.fxml;

    exports org.example.barobaro;
    exports org.example.barobaro.controller;
}