package org.example.barobaro.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.barobaro.dao.AppointmentDAO;
import org.example.barobaro.dao.ClientDAO;
import org.example.barobaro.dao.BarberDAO;
import org.example.barobaro.dao.ServiceDAO;
import org.example.barobaro.model.*;
import org.example.barobaro.util.TimeSlotChecker;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class AppointmentController {

    @FXML
    private TableView<Appointment> appointmentsTable;

    @FXML
    private TableColumn<Appointment, String> clientColumn;

    @FXML
    private TableColumn<Appointment, String> barberColumn;

    @FXML
    private TableColumn<Appointment, String> serviceColumn;

    @FXML
    private TableColumn<Appointment, String> dateColumn;

    @FXML
    private TableColumn<Appointment, String> statusColumn;

    @FXML
    private ComboBox<Client> clientComboBox;

    @FXML
    private ComboBox<Barber> barberComboBox;

    @FXML
    private ListView<Service> availableServicesList;

    @FXML
    private ListView<Service> selectedServicesList;

    @FXML
    private DatePicker datePicker;

    @FXML
    private ComboBox<String> hourComboBox;

    @FXML
    private ComboBox<String> minuteComboBox;

    @FXML
    private TextArea notesArea;

    @FXML
    private Label timeSlotStatusLabel;

    @FXML
    private Button addButton;

    @FXML
    private Button updateButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Button completeButton;

    @FXML
    private Button clearButton;

    @FXML
    private Button refreshButton;

    @FXML
    private DatePicker filterDatePicker;

    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final BarberDAO barberDAO = new BarberDAO();
    private final ServiceDAO serviceDAO = new ServiceDAO();
    private final TimeSlotChecker timeSlotChecker = new TimeSlotChecker();

    private final ObservableList<Appointment> appointments = FXCollections.observableArrayList();
    private final ObservableList<Client> clients = FXCollections.observableArrayList();
    private final ObservableList<Barber> barbers = FXCollections.observableArrayList();
    private final ObservableList<Service> services = FXCollections.observableArrayList();

    private Appointment selectedAppointment;

    // Форматтер для русской даты
    private final DateTimeFormatter russianDateTimeFormatter =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", new Locale("ru"));


    @FXML
    public void initialize() {
        System.out.println("AppointmentController инициализирован!");
        setupTable();
        loadAllData();
        setupComboBoxes();
        setupSelectionListener();
        setupTimeComboBoxes();
        setupDatePickerListeners();

        updateButton.setDisable(true);
        deleteButton.setDisable(true);
        cancelButton.setDisable(true);
        completeButton.setDisable(true);

        datePicker.setValue(LocalDate.now());
        filterDatePicker.setValue(LocalDate.now());

        loadAppointmentsByDate(LocalDate.now());

        // Устанавливаем множественный выбор для availableServicesList
        availableServicesList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
    }

    // ========== МЕТОДЫ ДЛЯ РАБОТЫ С МНОЖЕСТВОМ УСЛУГ ==========

    @FXML
    private void addSelectedServices() {
        ObservableList<Service> selected = availableServicesList.getSelectionModel()
                .getSelectedItems();
        selectedServicesList.getItems().addAll(selected);
        availableServicesList.getItems().removeAll(selected);
        checkTimeSlot();
    }

    @FXML
    private void removeSelectedServices() {
        ObservableList<Service> selected = selectedServicesList.getSelectionModel()
                .getSelectedItems();
        availableServicesList.getItems().addAll(selected);
        selectedServicesList.getItems().removeAll(selected);
        checkTimeSlot();
    }

    private int calculateTotalDuration() {
        int totalDuration = 0;
        for (Service service : selectedServicesList.getItems()) {
            totalDuration += service.getDurationMinutes(); // ← ИСПРАВЬ ТУТ
        }
        return totalDuration;
    }

    private double calculateTotalPrice() {
        double totalPrice = 0;
        for (Service service : selectedServicesList.getItems()) {
            totalPrice += service.getPrice();
        }
        return totalPrice;
    }

    private String getServicesNames() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < selectedServicesList.getItems().size(); i++) {
            sb.append(selectedServicesList.getItems().get(i).getName());
            if (i < selectedServicesList.getItems().size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    private String getServicesNamesForTable(List<Service> servicesList) {
        if (servicesList == null || servicesList.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < servicesList.size(); i++) {
            sb.append(servicesList.get(i).getName());
            if (i < servicesList.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    private void refreshData() {
        try {
            System.out.println("Обновление данных в AppointmentController...");

            Client selectedClient = clientComboBox.getValue();
            Barber selectedBarber = barberComboBox.getValue();
            List<Service> selectedServices = new ArrayList<>(selectedServicesList.getItems());

            List<Client> newClients = clientDAO.getAllClients();
            List<Barber> newBarbers = barberDAO.getAllBarbers();
            List<Service> newServices = serviceDAO.getAllServices();

            clients.clear();
            clients.addAll(newClients);

            barbers.clear();
            barbers.addAll(newBarbers);

            services.clear();
            services.addAll(newServices);

            System.out.println("Данные обновлены: клиентов=" + clients.size() +
                    ", барберов=" + barbers.size() +
                    ", услуг=" + services.size());

            if (selectedClient != null) {
                clientComboBox.getSelectionModel().select(selectedClient);
            }
            if (selectedBarber != null) {
                barberComboBox.getSelectionModel().select(selectedBarber);
            }

            // Обновляем списки услуг
            availableServicesList.getItems().setAll(newServices);
            availableServicesList.getItems().removeAll(selectedServices);
            selectedServicesList.getItems().setAll(selectedServices);

        } catch (SQLException e) {
            showError("Ошибка обновления данных", e.getMessage());
        }
    }

    private void loadAllData() {
        try {
            clients.clear();
            clients.addAll(clientDAO.getAllClients());

            barbers.clear();
            barbers.addAll(barberDAO.getAllBarbers());

            services.clear();
            services.addAll(serviceDAO.getAllServices());

            System.out.println("Данные загружены: клиентов=" + clients.size() +
                    ", барберов=" + barbers.size() +
                    ", услуг=" + services.size());

            // Загружаем услуги в ListView
            availableServicesList.getItems().setAll(services);
            selectedServicesList.getItems().clear();

        } catch (SQLException e) {
            showError("Ошибка загрузки данных", e.getMessage());
        }
    }

    @FXML
    private void handleRefreshData() {
        loadAllData();
        loadAppointmentsByDate(filterDatePicker.getValue());
        showInfo("Данные обновлены", "Списки клиентов, барберов и услуг обновлены.");
    }

    private void setupTable() {
        clientColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getClient().getFullName()));
        barberColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getBarber().getFullName()));

        // Изменяем для отображения нескольких услуг
        serviceColumn.setCellValueFactory(cellData -> {
            List<Service> services = cellData.getValue().getServices();
            return new javafx.beans.property.SimpleStringProperty(getServicesNamesForTable(services));
        });

        // Форматируем дату на русском
        dateColumn.setCellValueFactory(cellData -> {
            LocalDateTime dateTime = cellData.getValue().getDateTime();
            String formattedDate = dateTime.format(russianDateTimeFormatter);
            return new javafx.beans.property.SimpleStringProperty(formattedDate);
        });

        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        appointmentsTable.setItems(appointments);
    }

    private void setupComboBoxes() {
        clientComboBox.setItems(clients);
        barberComboBox.setItems(barbers);
        // serviceComboBox больше не используем
    }

    private void setupTimeComboBoxes() {
        for (int i = 9; i <= 21; i++) {
            hourComboBox.getItems().add(String.format("%02d", i));
        }

        minuteComboBox.getItems().addAll("00", "30");

        hourComboBox.getSelectionModel().select(0);
        minuteComboBox.getSelectionModel().select(0);
    }

    private void setupDatePickerListeners() {
        datePicker.valueProperty().addListener((observable, oldValue, newValue) -> {
            checkTimeSlot();
        });

        hourComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            checkTimeSlot();
        });

        minuteComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            checkTimeSlot();
        });

        barberComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            checkTimeSlot();
        });

        // Слушатель для выбранных услуг
        selectedServicesList.getItems().addListener((javafx.collections.ListChangeListener<Service>) change -> {
            checkTimeSlot();
        });
    }

    private void setupSelectionListener() {
        appointmentsTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        selectedAppointment = newValue;
                        fillForm(newValue);
                        updateButton.setDisable(false);
                        deleteButton.setDisable(false);

                        boolean isPlanned = "запланирован".equals(newValue.getStatus());
                        cancelButton.setDisable(!isPlanned);
                        completeButton.setDisable(!isPlanned);
                    } else {
                        updateButton.setDisable(true);
                        deleteButton.setDisable(true);
                        cancelButton.setDisable(true);
                        completeButton.setDisable(true);
                        clearForm();
                    }
                });
    }

    private void fillForm(Appointment appointment) {
        // Клиент
        for (Client client : clients) {
            if (client.getId() == appointment.getClient().getId()) {
                clientComboBox.getSelectionModel().select(client);
                break;
            }
        }

        // Барбер
        for (Barber barber : barbers) {
            if (barber.getId() == appointment.getBarber().getId()) {
                barberComboBox.getSelectionModel().select(barber);
                break;
            }
        }

        // Услуги
        List<Service> appointmentServices = appointment.getServices();
        selectedServicesList.getItems().setAll(appointmentServices);
        availableServicesList.getItems().removeAll(appointmentServices);

        datePicker.setValue(appointment.getDateTime().toLocalDate());
        hourComboBox.getSelectionModel().select(
                String.format("%02d", appointment.getDateTime().getHour()));
        minuteComboBox.getSelectionModel().select(
                String.format("%02d", appointment.getDateTime().getMinute()));
        notesArea.setText(appointment.getNotes() != null ? appointment.getNotes() : "");

        checkTimeSlot();
    }

    private void clearForm() {
        clientComboBox.getSelectionModel().clearSelection();
        barberComboBox.getSelectionModel().clearSelection();

        // Возвращаем выбранные услуги в доступные
        availableServicesList.getItems().addAll(selectedServicesList.getItems());
        selectedServicesList.getItems().clear();

        datePicker.setValue(LocalDate.now());
        hourComboBox.getSelectionModel().select(0);
        minuteComboBox.getSelectionModel().select(0);
        notesArea.clear();
        timeSlotStatusLabel.setText("");
        appointmentsTable.getSelectionModel().clearSelection();
        selectedAppointment = null;
    }

    private void checkTimeSlot() {
        if (barberComboBox.getValue() == null ||
                selectedServicesList.getItems().isEmpty() ||
                datePicker.getValue() == null ||
                hourComboBox.getValue() == null ||
                minuteComboBox.getValue() == null) {

            timeSlotStatusLabel.setText("Заполните все поля");
            timeSlotStatusLabel.setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
            addButton.setDisable(true);
            updateButton.setDisable(selectedAppointment == null);
            return;
        }

        LocalDateTime selectedDateTime = getSelectedDateTime();
        if (selectedDateTime == null) {
            timeSlotStatusLabel.setText("Некорректное время");
            timeSlotStatusLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            addButton.setDisable(true);
            return;
        }

        if (selectedDateTime.isBefore(LocalDateTime.now())) {
            timeSlotStatusLabel.setText("Нельзя записать на прошедшее время");
            timeSlotStatusLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            addButton.setDisable(true);
            return;
        }

        if (selectedDateTime.getHour() < 9 || selectedDateTime.getHour() > 21 ||
                (selectedDateTime.getHour() == 21 && selectedDateTime.getMinute() > 0)) {
            timeSlotStatusLabel.setText("Барбершоп работает с 9:00 до 21:00");
            timeSlotStatusLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            addButton.setDisable(true);
            return;
        }

        // Получаем первую услугу для проверки (в старой логике была только одна услуга)
        Service firstService = selectedServicesList.getItems().isEmpty() ? null :
                selectedServicesList.getItems().get(0);
        String status = timeSlotChecker.checkTimeSlot(
                selectedDateTime,
                barberComboBox.getValue(),
                firstService
        );

        // Обновляем статус с информацией об услугах
        int totalDuration = calculateTotalDuration();
        double totalPrice = calculateTotalPrice();
        String servicesInfo = String.format(" (%d услуг, %d мин, %.2f руб)",
                selectedServicesList.getItems().size(), totalDuration, totalPrice);

        timeSlotStatusLabel.setText(status + servicesInfo);

        boolean isTimeSlotAvailable = "Время доступно".equals(status);

        if (selectedAppointment != null) {
            LocalDateTime oldDateTime = selectedAppointment.getDateTime();
            Barber oldBarber = selectedAppointment.getBarber();

            if (oldDateTime.equals(selectedDateTime) &&
                    oldBarber.getId() == barberComboBox.getValue().getId()) {
                isTimeSlotAvailable = true;
            }
        }

        if (isTimeSlotAvailable) {
            timeSlotStatusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
            addButton.setDisable(false);
            updateButton.setDisable(selectedAppointment == null);
        } else {
            timeSlotStatusLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            addButton.setDisable(true);
            updateButton.setDisable(true);
        }
    }

    private LocalDateTime getSelectedDateTime() {
        try {
            if (datePicker.getValue() == null ||
                    hourComboBox.getValue() == null ||
                    minuteComboBox.getValue() == null) {
                return null;
            }

            return LocalDateTime.of(
                    datePicker.getValue(),
                    java.time.LocalTime.of(
                            Integer.parseInt(hourComboBox.getValue()),
                            Integer.parseInt(minuteComboBox.getValue())
                    )
            );
        } catch (Exception e) {
            System.err.println("Ошибка при создании LocalDateTime: " + e.getMessage());
            return null;
        }
    }

    @FXML
    private void handleAddAppointment() {
        if (validateForm()) {
            Appointment appointment = new Appointment();
            appointment.setClient(clientComboBox.getValue());
            appointment.setBarber(barberComboBox.getValue());
            appointment.setServices(new ArrayList<>(selectedServicesList.getItems()));
            appointment.setDateTime(getSelectedDateTime());
            appointment.setNotes(notesArea.getText().trim());

            // Устанавливаем общую длительность и стоимость
            appointment.setTotalDuration(calculateTotalDuration());
            appointment.setTotalPrice(calculateTotalPrice());

            try {
                appointmentDAO.addAppointment(appointment);
                loadAppointmentsByDate(datePicker.getValue());
                clearForm();
                showInfo("Запись добавлена", "Запись успешно добавлена в расписание.");
            } catch (SQLException e) {
                showError("Ошибка добавления записи", e.getMessage());
            }
        }
    }

    @FXML
    private void handleUpdateAppointment() {
        if (selectedAppointment != null && validateForm()) {
            selectedAppointment.setClient(clientComboBox.getValue());
            selectedAppointment.setBarber(barberComboBox.getValue());
            selectedAppointment.setServices(new ArrayList<>(selectedServicesList.getItems()));
            selectedAppointment.setDateTime(getSelectedDateTime());
            selectedAppointment.setNotes(notesArea.getText().trim());
            selectedAppointment.setTotalDuration(calculateTotalDuration());
            selectedAppointment.setTotalPrice(calculateTotalPrice());

            try {
                appointmentDAO.updateAppointment(selectedAppointment);
                loadAppointmentsByDate(datePicker.getValue());
                appointmentsTable.refresh();
                showInfo("Запись обновлена", "Данные записи успешно обновлены.");
            } catch (SQLException e) {
                showError("Ошибка обновления записи", e.getMessage());
            }
        }
    }

    @FXML
    private void handleDeleteAppointment() {
        if (selectedAppointment != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удаление записи");
            alert.setContentText("Вы уверены, что хотите удалить запись?");

            if (alert.showAndWait().orElse(null) == ButtonType.OK) {
                try {
                    appointmentDAO.deleteAppointment(selectedAppointment.getId());
                    loadAppointmentsByDate(datePicker.getValue());
                    clearForm();
                    showInfo("Запись удалена", "Запись успешно удалена.");
                } catch (SQLException e) {
                    showError("Ошибка удаления записи", e.getMessage());
                }
            }
        }
    }

    @FXML
    private void handleCancelAppointment() {
        if (selectedAppointment != null) {
            try {
                appointmentDAO.cancelAppointment(selectedAppointment.getId());
                loadAppointmentsByDate(datePicker.getValue());
                appointmentsTable.refresh();
                showInfo("Запись отменена", "Запись успешно отменена.");
                clearForm();
            } catch (SQLException e) {
                showError("Ошибка отмены записи", e.getMessage());
            }
        }
    }

    @FXML
    private void handleCompleteAppointment() {
        if (selectedAppointment != null) {
            try {
                appointmentDAO.completeAppointment(selectedAppointment.getId());
                loadAppointmentsByDate(datePicker.getValue());
                appointmentsTable.refresh();
                showInfo("Запись завершена", "Запись отмечена как выполненная.");
                clearForm();
            } catch (SQLException e) {
                showError("Ошибка завершения записи", e.getMessage());
            }
        }
    }

    @FXML
    private void handleClearForm() {
        clearForm();
    }

    @FXML
    private void handleFilterByDate() {
        if (filterDatePicker.getValue() != null) {
            loadAppointmentsByDate(filterDatePicker.getValue());
        }
    }

    @FXML
    private void handleShowAll() {
        try {
            appointments.clear();
            appointments.addAll(appointmentDAO.getAllAppointments());
        } catch (SQLException e) {
            showError("Ошибка загрузки записей", e.getMessage());
        }
    }

    private void loadAppointmentsByDate(LocalDate date) {
        try {
            appointments.clear();
            appointments.addAll(appointmentDAO.getAppointmentsByDate(date.atStartOfDay()));
            System.out.println("Загружено записей на " + date + ": " + appointments.size());
        } catch (SQLException e) {
            showError("Ошибка загрузки записей", e.getMessage());
        }
    }

    private boolean validateForm() {
        if (clientComboBox.getValue() == null) {
            showError("Ошибка валидации", "Выберите клиента.");
            return false;
        }
        if (barberComboBox.getValue() == null) {
            showError("Ошибка валидации", "Выберите барбера.");
            return false;
        }
        if (selectedServicesList.getItems().isEmpty()) {
            showError("Ошибка валидации", "Выберите хотя бы одну услугу.");
            return false;
        }
        if (datePicker.getValue() == null) {
            showError("Ошибка валидации", "Выберите дату.");
            return false;
        }
        if (hourComboBox.getValue() == null || minuteComboBox.getValue() == null) {
            showError("Ошибка валидации", "Выберите время.");
            return false;
        }

        LocalDateTime selectedDateTime = getSelectedDateTime();
        if (selectedDateTime == null) {
            showError("Ошибка валидации", "Некорректное время.");
            return false;
        }

        if (!"Время доступно".equals(timeSlotStatusLabel.getText()) &&
                !timeSlotStatusLabel.getText().contains("доступно")) {
            showError("Ошибка валидации", "Выбранное время недоступно. Проверьте статус.");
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

    @FXML
    private void handleRefreshLists() {
        System.out.println("=== ОБНОВЛЕНИЕ СПИСКОВ ВКЛАДКИ 'ЗАПИСИ' ===");

        try {
            Client selectedClient = clientComboBox.getValue();
            Barber selectedBarber = barberComboBox.getValue();
            List<Service> selectedServices = new ArrayList<>(selectedServicesList.getItems());

            List<Client> newClients = clientDAO.getAllClients();
            List<Barber> newBarbers = barberDAO.getAllBarbers();
            List<Service> newServices = serviceDAO.getAllServices();

            clients.clear();
            clients.addAll(newClients);

            barbers.clear();
            barbers.addAll(newBarbers);

            services.clear();
            services.addAll(newServices);

            if (selectedClient != null) {
                for (Client client : clients) {
                    if (client.getId() == selectedClient.getId()) {
                        clientComboBox.setValue(client);
                        break;
                    }
                }
            }

            if (selectedBarber != null) {
                for (Barber barber : barbers) {
                    if (barber.getId() == selectedBarber.getId()) {
                        barberComboBox.setValue(barber);
                        break;
                    }
                }
            }

            // Обновляем списки услуг
            availableServicesList.getItems().setAll(newServices);
            availableServicesList.getItems().removeAll(selectedServices);
            selectedServicesList.getItems().setAll(selectedServices);

        } catch (SQLException e) {
            System.err.println("Ошибка при обновлении списков: " + e.getMessage());

            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Ошибка обновления");
            error.setHeaderText(null);
            error.setContentText("Не удалось обновить списки: " + e.getMessage());
            error.showAndWait();
        }
    }
}