package org.example.barobaro.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.barobaro.dao.ServiceDAO;
import org.example.barobaro.model.Service;

import java.sql.SQLException;

public class ServiceController {

    @FXML
    private TableView<Service> servicesTable;

    @FXML
    private TableColumn<Service, Integer> idColumn;

    @FXML
    private TableColumn<Service, String> nameColumn;

    @FXML
    private TableColumn<Service, Double> priceColumn;

    @FXML
    private TableColumn<Service, Integer> durationColumn;

    @FXML
    private TextField nameField;

    @FXML
    private TextField priceField;

    @FXML
    private TextField durationField;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private Button addButton;

    @FXML
    private Button updateButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button clearButton;

    private final ServiceDAO serviceDAO = new ServiceDAO();
    private final ObservableList<Service> services = FXCollections.observableArrayList();
    private Service selectedService;

    @FXML
    public void initialize() {
        System.out.println("ServiceController инициализирован!");
        setupTable();
        loadServices();
        setupSelectionListener();

        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        durationColumn.setCellValueFactory(new PropertyValueFactory<>("durationMinutes"));

        servicesTable.setItems(services);
    }

    private void loadServices() {
        try {
            services.clear();
            services.addAll(serviceDAO.getAllServices());
            System.out.println("Загружено услуг: " + services.size());
        } catch (SQLException e) {
            showError("Ошибка загрузки услуг", e.getMessage());
        }
    }

    private void setupSelectionListener() {
        servicesTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        selectedService = newValue;
                        fillForm(newValue);
                        updateButton.setDisable(false);
                        deleteButton.setDisable(false);
                    } else {
                        // Если строка снята с выделения
                        updateButton.setDisable(true);
                        deleteButton.setDisable(true);
                        clearForm();
                    }
                });
    }

    private void fillForm(Service service) {
        nameField.setText(service.getName());
        priceField.setText(String.valueOf(service.getPrice()));
        durationField.setText(String.valueOf(service.getDurationMinutes()));
        descriptionArea.setText(service.getDescription() != null ? service.getDescription() : "");
    }

    // ДОБАВИТЬ ЭТОТ МЕТОД
    private void clearForm() {
        nameField.clear();
        priceField.clear();
        durationField.clear();
        descriptionArea.clear();
    }

    @FXML
    private void handleAddService() {
        if (validateForm()) {
            Service service = new Service();
            service.setName(nameField.getText().trim());
            service.setPrice(Double.parseDouble(priceField.getText().trim()));
            service.setDurationMinutes(Integer.parseInt(durationField.getText().trim()));
            service.setDescription(descriptionArea.getText().trim());

            try {
                serviceDAO.addService(service);
                loadServices();
                clearForm();
                showInfo("Услуга добавлена", "Услуга успешно добавлена в базу данных.");
            } catch (SQLException e) {
                showError("Ошибка добавления услуги", e.getMessage());
            }
        }
    }

    @FXML
    private void handleUpdateService() {
        if (selectedService != null && validateForm()) {
            selectedService.setName(nameField.getText().trim());
            selectedService.setPrice(Double.parseDouble(priceField.getText().trim()));
            selectedService.setDurationMinutes(Integer.parseInt(durationField.getText().trim()));
            selectedService.setDescription(descriptionArea.getText().trim());

            try {
                serviceDAO.updateService(selectedService);
                loadServices();
                servicesTable.refresh(); // Обновляем отображение таблицы
                showInfo("Услуга обновлена", "Данные услуги успешно обновлены.");
            } catch (SQLException e) {
                showError("Ошибка обновления услуги", e.getMessage());
            }
        }
    }

    @FXML
    private void handleDeleteService() {
        if (selectedService != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удаление услуги");
            alert.setContentText("Вы уверены, что хотите удалить услугу \"" +
                    selectedService.getName() + "\"?");

            if (alert.showAndWait().orElse(null) == ButtonType.OK) {
                try {
                    serviceDAO.deleteService(selectedService.getId());
                    loadServices();
                    clearForm();
                    updateButton.setDisable(true);
                    deleteButton.setDisable(true);
                    showInfo("Услуга удалена", "Услуга успешно удалена из базы данных.");
                } catch (SQLException e) {
                    showError("Ошибка удаления услуги", e.getMessage());
                }
            }
        }
    }

    @FXML
    private void handleClearForm() {
        clearForm();
        servicesTable.getSelectionModel().clearSelection();
        selectedService = null;
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    private boolean validateForm() {
        if (nameField.getText().trim().isEmpty()) {
            showError("Ошибка валидации", "Введите название услуги.");
            return false;
        }

        try {
            double price = Double.parseDouble(priceField.getText().trim());
            if (price <= 0) {
                showError("Ошибка валидации", "Цена должна быть больше 0.");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Ошибка валидации", "Введите корректную цену.");
            return false;
        }

        try {
            int duration = Integer.parseInt(durationField.getText().trim());
            if (duration <= 0) {
                showError("Ошибка валидации", "Длительность должна быть больше 0.");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Ошибка валидации", "Введите корректную длительность в минутах.");
            return false;
        }

        return true;
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}