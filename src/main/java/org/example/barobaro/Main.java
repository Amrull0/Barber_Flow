package org.example.barobaro;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        System.out.println(" ЗАПУСК ПРИЛОЖЕНИЯ <<Barber Flow>>");

        // Загружаем FXML напрямую через FXMLLoader
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/barobaro/view/main.fxml"));

        System.out.println("Загружаем FXML");
        Scene scene = new Scene(loader.load(), 1200, 700);

        // Загружаем CSS
        String css = getClass().getResource("/org/example/barobaro/style.css").toExternalForm();
        scene.getStylesheets().add(css);
        System.out.println("CSS загружен: " + css);

        stage.setTitle("Barber Flow - Система управления барбершопом");
        stage.setScene(scene);
        stage.show();

        System.out.println(" <<Приложение успешно запущено!>>");
    }

    public static void main(String[] args) {
        launch(args);
    }
}