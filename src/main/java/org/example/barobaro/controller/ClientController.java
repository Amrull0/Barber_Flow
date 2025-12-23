package org.example.barobaro.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.barobaro.dao.ClientDAO;
import org.example.barobaro.model.Client;

import java.sql.SQLException;

public class ClientController {

    @FXML
    private TableView<Client> clientsTable;

    @FXML
    private TableColumn<Client, Integer> idColumn;

    @FXML
    private TableColumn<Client, String> lastNameColumn;

    @FXML
    private TableColumn<Client, String> firstNameColumn;

    @FXML
    private TableColumn<Client, String> phoneColumn;

    @FXML
    private TextField searchField;

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField phoneField;

    @FXML
    private Button addButton;

    @FXML
    private Button updateButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button clearButton;

    private final ClientDAO clientDAO = new ClientDAO();
    private final ObservableList<Client> clients = FXCollections.observableArrayList();
    private Client selectedClient;

    @FXML
    public void initialize() {
        System.out.println("ClientController инициализирован!");
        setupTable();
        loadClients();
        setupSelectionListener();

        // Деактивируем кнопки редактирования/удаления пока не выбран клиент
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));

        clientsTable.setItems(clients);
    }

    private void loadClients() {
        try {
            clients.clear();
            clients.addAll(clientDAO.getAllClients());
            System.out.println("Загружено клиентов: " + clients.size());
        } catch (SQLException e) {
            showError("Ошибка загрузки клиентов", e.getMessage());
        }
    }

    private void setupSelectionListener() {
        clientsTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        selectedClient = newValue;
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

    private void fillForm(Client client) {
        firstNameField.setText(client.getFirstName());
        lastNameField.setText(client.getLastName());
        phoneField.setText(client.getPhone());
    }

    @FXML
    private void handleAddClient() {
        if (validateForm()) {
            Client client = new Client(
                    firstNameField.getText().trim(),
                    lastNameField.getText().trim(),
                    phoneField.getText().trim()
            );

            try {
                clientDAO.addClient(client);
                loadClients(); // Обновляем таблицу
                clearForm();
                showInfo("Клиент добавлен", "Клиент успешно добавлен в базу данных.");
            } catch (SQLException e) {
                showError("Ошибка добавления клиента", e.getMessage());
            }
        }
    }

    @FXML
    private void handleUpdateClient() {
        if (selectedClient != null && validateForm()) {
            selectedClient.setFirstName(firstNameField.getText().trim());
            selectedClient.setLastName(lastNameField.getText().trim());
            selectedClient.setPhone(phoneField.getText().trim());

            try {
                clientDAO.updateClient(selectedClient);
                loadClients(); // Обновляем таблицу

                // Обновляем выбранную строку в таблице
                clientsTable.refresh();

                showInfo("Клиент обновлен", "Данные клиента успешно обновлены.");
            } catch (SQLException e) {
                showError("Ошибка обновления клиента", e.getMessage());
            }
        }
    }

    @FXML
    private void handleDeleteClient() {
        if (selectedClient != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удаление клиента");
            alert.setContentText("Вы уверены, что хотите удалить клиента " +
                    selectedClient.getFullName() + "?");

            if (alert.showAndWait().orElse(null) == ButtonType.OK) {
                try {
                    clientDAO.deleteClient(selectedClient.getId());
                    loadClients(); // Обновляем таблицу
                    clearForm();
                    updateButton.setDisable(true);
                    deleteButton.setDisable(true);
                    showInfo("Клиент удален", "Клиент успешно удален из базы данных.");
                } catch (SQLException e) {
                    showError("Ошибка удаления клиента", e.getMessage());
                }
            }
        }
    }

    @FXML
    private void handleClearForm() {
        clearForm();
        clientsTable.getSelectionModel().clearSelection();
        selectedClient = null;
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadClients();
        } else {
            try {
                clients.clear();
                clients.addAll(clientDAO.searchClients(searchTerm));
            } catch (SQLException e) {
                showError("Ошибка поиска", e.getMessage());
            }
        }
    }

    // МЕТОД clearForm() КОТОРЫЙ ОТСУТСТВОВАЛ
    private void clearForm() {
        firstNameField.clear();
        lastNameField.clear();
        phoneField.clear();
    }

    private boolean validateForm() {
        if (firstNameField.getText().trim().isEmpty()) {
            showError("Ошибка валидации", "Введите имя клиента.");
            return false;
        }
        if (lastNameField.getText().trim().isEmpty()) {
            showError("Ошибка валидации", "Введите фамилию клиента.");
            return false;
        }
        if (phoneField.getText().trim().isEmpty()) {
            showError("Ошибка валидации", "Введите телефон клиента.");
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