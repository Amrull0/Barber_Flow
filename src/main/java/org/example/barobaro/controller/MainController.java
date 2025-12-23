package org.example.barobaro.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import java.io.IOException;

public class MainController {

    @FXML
    private TabPane mainTabPane;

    @FXML
    private Tab clientsTab;

    @FXML
    private Tab barbersTab;

    @FXML
    private Tab servicesTab;

    @FXML
    private Tab appointmentsTab;

    @FXML
    private Tab scheduleTab;

    @FXML
    public void initialize() {
        System.out.println("MainController инициализирован!");
        try {
            // Загружаем содержимое для каждой вкладки
            loadTabContent(clientsTab, "/org/example/barobaro/view/clients.fxml");
            loadTabContent(barbersTab, "/org/example/barobaro/view/barbers.fxml");
            loadTabContent(servicesTab, "/org/example/barobaro/view/service.fxml");
            loadTabContent(appointmentsTab, "/org/example/barobaro/view/appointment.fxml");
            loadTabContent(scheduleTab, "/org/example/barobaro/view/schedule.fxml");

            System.out.println("Все вкладки успешно загружены!");
        } catch (IOException e) {
            System.err.println("Ошибка загрузки содержимого вкладок:");
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private void loadTabContent(Tab tab, String fxmlPath) throws IOException {
        System.out.println("Загружаю: " + fxmlPath);

        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent content = loader.load();
        tab.setContent(content);

        System.out.println("Успешно загружено: " + fxmlPath);
    }
}