package org.example.barobaro.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.barobaro.dao.BarberDAO;
import org.example.barobaro.model.Barber;

import java.sql.SQLException;

public class BarberController {

    @FXML
    private TableView<Barber> barbersTable;

    @FXML
    private TableColumn<Barber, Integer> idColumn;

    @FXML
    private TableColumn<Barber, String> lastNameColumn;

    @FXML
    private TableColumn<Barber, String> firstNameColumn;

    @FXML
    private TableColumn<Barber, String> specializationColumn;

    @FXML
    private TableColumn<Barber, Boolean> activeColumn;

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField specializationField;

    @FXML
    private CheckBox activeCheckBox;

    @FXML
    private Button addButton;

    @FXML
    private Button updateButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button clearButton;

    private final BarberDAO barberDAO = new BarberDAO();
    private final ObservableList<Barber> barbers = FXCollections.observableArrayList();
    private Barber selectedBarber;

    @FXML
    public void initialize() {
        setupTable();
        loadBarbers();
        setupSelectionListener();

        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        specializationColumn.setCellValueFactory(new PropertyValueFactory<>("specialization"));
        activeColumn.setCellValueFactory(new PropertyValueFactory<>("active"));

        barbersTable.setItems(barbers);
    }

    private void loadBarbers() {
        try {
            barbers.clear();
            barbers.addAll(barberDAO.getAllBarbersIncludingInactive());
        } catch (SQLException e) {
            showError("Ошибка загрузки барберов", e.getMessage());
        }
    }

    private void setupSelectionListener() {
        barbersTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        selectedBarber = newValue;
                        fillForm(newValue);
                        updateButton.setDisable(false);
                        deleteButton.setDisable(false);
                    }
                });
    }

    private void fillForm(Barber barber) {
        firstNameField.setText(barber.getFirstName());
        lastNameField.setText(barber.getLastName());
        specializationField.setText(barber.getSpecialization());
        activeCheckBox.setSelected(barber.isActive());
    }

    @FXML
    private void handleAddBarber() {
        if (validateForm()) {
            Barber barber = new Barber(
                    firstNameField.getText().trim(),
                    lastNameField.getText().trim(),
                    specializationField.getText().trim()
            );
            barber.setActive(activeCheckBox.isSelected());

            try {
                barberDAO.addBarber(barber);
                loadBarbers();
                clearForm();
                showInfo("Барбер добавлен", "Барбер успешно добавлен в базу данных.");
            } catch (SQLException e) {
                showError("Ошибка добавления барбера", e.getMessage());
            }
        }
    }

    @FXML
    private void handleUpdateBarber() {
        if (selectedBarber != null && validateForm()) {
            selectedBarber.setFirstName(firstNameField.getText().trim());
            selectedBarber.setLastName(lastNameField.getText().trim());
            selectedBarber.setSpecialization(specializationField.getText().trim());
            selectedBarber.setActive(activeCheckBox.isSelected());

            try {
                barberDAO.updateBarber(selectedBarber);
                loadBarbers();
                showInfo("Барбер обновлен", "Данные барбера успешно обновлены.");
            } catch (SQLException e) {
                showError("Ошибка обновления барбера", e.getMessage());
            }
        }
    }

    @FXML
    private void handleDeleteBarber() {
        if (selectedBarber != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удаление барбера");
            alert.setContentText("Вы уверены, что хотите удалить барбера " +
                    selectedBarber.getFullName() + "?");

            if (alert.showAndWait().orElse(null) == ButtonType.OK) {
                try {
                    barberDAO.deleteBarber(selectedBarber.getId());
                    loadBarbers();
                    clearForm();
                    updateButton.setDisable(true);
                    deleteButton.setDisable(true);
                    showInfo("Барбер удален", "Барбер успешно удален из базы данных.");
                } catch (SQLException e) {
                    showError("Ошибка удаления барбера", e.getMessage());
                }
            }
        }
    }

    @FXML
    private void handleClearForm() {
        clearForm();
        barbersTable.getSelectionModel().clearSelection();
        selectedBarber = null;
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    private boolean validateForm() {
        if (firstNameField.getText().trim().isEmpty()) {
            showError("Ошибка валидации", "Введите имя барбера.");
            return false;
        }
        if (lastNameField.getText().trim().isEmpty()) {
            showError("Ошибка валидации", "Введите фамилию барбера.");
            return false;
        }
        return true;
    }

    private void clearForm() {
        firstNameField.clear();
        lastNameField.clear();
        specializationField.clear();
        activeCheckBox.setSelected(true);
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