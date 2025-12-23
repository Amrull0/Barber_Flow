package org.example.barobaro.controller;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import org.example.barobaro.dao.AppointmentDAO;
import org.example.barobaro.dao.BarberDAO;
import org.example.barobaro.model.*;
import org.example.barobaro.util.DateHelper;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScheduleController {

    @FXML
    private DatePicker scheduleDatePicker;

    @FXML
    private ComboBox<Barber> barberFilterComboBox;

    @FXML
    private VBox scheduleContainer;

    @FXML
    private Label currentDateLabel;

    @FXML
    private Button refreshScheduleButton;
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final BarberDAO barberDAO = new BarberDAO();
    private final ObservableList<Barber> barbers = FXCollections.observableArrayList();
    private LocalDate currentDate;

    @FXML
    public void initialize() {
        currentDate = LocalDate.now();
        scheduleDatePicker.setValue(currentDate);
        updateDateLabel();

        loadBarbers();
        setupListeners();
        loadSchedule();
        System.out.println("ScheduleController инициализирован!");

    }

    @FXML
    private void handleRefreshSchedule() {
        System.out.println("Обновление расписания...");
        loadBarbers(); // Перезагружаем список барберов
        loadSchedule(); // Перезагружаем расписание
    }

    private void loadBarbers() {
        try {
            barbers.clear();
            barbers.addAll(barberDAO.getAllBarbers());
            barberFilterComboBox.setItems(barbers);
            barberFilterComboBox.getItems().add(0, null); // Добавляем "Все барберы"
            barberFilterComboBox.getSelectionModel().select(0);
        } catch (SQLException e) {
            showError("Ошибка загрузки барберов", e.getMessage());
        }
    }

    private void setupListeners() {
        scheduleDatePicker.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                currentDate = newValue;
                updateDateLabel();
                loadSchedule();
            }
        });

        barberFilterComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            loadSchedule();
        });
    }

    @FXML
    private void handlePreviousDay() {
        currentDate = currentDate.minusDays(1);
        scheduleDatePicker.setValue(currentDate);
    }

    @FXML
    private void handleToday() {
        currentDate = LocalDate.now();
        scheduleDatePicker.setValue(currentDate);
    }

    @FXML
    private void handleNextDay() {
        currentDate = currentDate.plusDays(1);
        scheduleDatePicker.setValue(currentDate);
    }

    @FXML
    private void handleRefresh() {
        loadSchedule();
    }

    private void updateDateLabel() {
        String dayOfWeek = DateHelper.getDayOfWeek(currentDate);
        currentDateLabel.setText(dayOfWeek + ", " + DateHelper.formatDate(currentDate));
    }

    private void loadSchedule() {
        scheduleContainer.getChildren().clear();

        try {
            Barber selectedBarber = barberFilterComboBox.getValue();

            if (selectedBarber == null) {
                // Показать расписание всех барберов
                for (Barber barber : barbers) {
                    if (barber != null && barber.isActive()) {
                        addBarberSchedule(barber);
                    }
                }
            } else {
                // Показать расписание выбранного барбера
                addBarberSchedule(selectedBarber);
            }

        } catch (Exception e) {
            showError("Ошибка загрузки расписания", e.getMessage());
        }
    }

    private void addBarberSchedule(Barber barber) {
        try {
            List<Appointment> appointments = appointmentDAO.getAppointmentsByBarberAndDate(
                    barber.getId(), currentDate.atStartOfDay()
            );

            // Создаем карту занятых слотов
            Map<LocalTime, Appointment> appointmentMap = new HashMap<>();
            for (Appointment appointment : appointments) {
                LocalTime startTime = appointment.getDateTime().toLocalTime();
                appointmentMap.put(startTime, appointment);
            }

            // Создаем панель для барбера
            VBox barberPanel = createBarberPanel(barber, appointmentMap);
            scheduleContainer.getChildren().add(barberPanel);

        } catch (SQLException e) {
            showError("Ошибка загрузки записей", e.getMessage());
        }
    }

    private VBox createBarberPanel(Barber barber, Map<LocalTime, Appointment> appointmentMap) {
        VBox panel = new VBox(5);
        panel.setStyle("-fx-padding: 10; -fx-background-color: white; -fx-border-color: #ddd; -fx-border-radius: 5;");

        // Заголовок с именем барбера
        HBox header = new HBox(10);
        header.setStyle("-fx-padding: 5 0; -fx-border-color: #eee; -fx-border-width: 0 0 1 0;");

        Label barberName = new Label(barber.getFullName());
        barberName.setFont(Font.font("System", FontWeight.BOLD, 14));
        barberName.setStyle("-fx-text-fill: #2c3e50;");

        Label specialization = new Label(barber.getSpecialization());
        specialization.setStyle("-fx-text-fill: #7f8c8d; -fx-font-style: italic;");

        header.getChildren().addAll(barberName, specialization);

        // Сетка времени
        GridPane timeGrid = new GridPane();
        timeGrid.setHgap(5);
        timeGrid.setVgap(5);

        // Рабочие часы: с 9:00 до 21:00
        LocalTime currentTime = LocalTime.of(9, 0);
        LocalTime endTime = LocalTime.of(21, 0);
        LocalTime now = LocalTime.now();

        int row = 0;
        while (currentTime.isBefore(endTime)) {
            LocalTime slotTime = currentTime;

            // Метка времени
            Label timeLabel = new Label(String.format("%02d:%02d",
                    slotTime.getHour(), slotTime.getMinute()));
            timeLabel.setMinWidth(60);
            timeLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #34495e;");

            // Ячейка расписания
            StackPane timeSlot = new StackPane();
            timeSlot.setMinHeight(30);
            timeSlot.setMinWidth(200);

            // Определяем статус слота
            Appointment appointment = appointmentMap.get(slotTime);
            boolean isNow = currentDate.equals(LocalDate.now()) &&
                    slotTime.getHour() == now.getHour() &&
                    Math.abs(slotTime.getMinute() - now.getMinute()) <= 30;

            if (appointment != null) {
                // Занятый слот
                timeSlot.setStyle("-fx-background-color: #f8d7da; -fx-border-color: #f5c6cb; -fx-border-radius: 3;");

                VBox appointmentInfo = new VBox(2);
                Label clientLabel = new Label("👤 " + appointment.getClient().getFullName());
                clientLabel.setStyle("-fx-font-size: 11; -fx-font-weight: bold;");

                String servicesText = appointment.getServices().stream()
                        .map(Service::getName)
                        .reduce((s1, s2) -> s1 + ", " + s2)
                        .orElse("Нет услуг");

                Label serviceLabel = new Label("✂ " + servicesText);
                serviceLabel.setStyle("-fx-font-size: 10; -fx-text-fill: #666;");

                appointmentInfo.getChildren().addAll(clientLabel, serviceLabel);
                timeSlot.getChildren().add(appointmentInfo);

            } else if (isNow) {
                // Текущее время
                timeSlot.setStyle("-fx-background-color: #fff3cd; -fx-border-color: #ffeaa7; -fx-border-radius: 3;");

                Label nowLabel = new Label("Сейчас");
                nowLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #856404; -fx-font-weight: bold;");
                timeSlot.getChildren().add(nowLabel);

            } else if (slotTime.isBefore(now) && currentDate.equals(LocalDate.now())) {
                // Прошедшее время
                timeSlot.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e9ecef; -fx-border-radius: 3;");

                Label pastLabel = new Label("Прошло");
                pastLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #6c757d;");
                timeSlot.getChildren().add(pastLabel);

            } else {
                // Свободный слот
                timeSlot.setStyle("-fx-background-color: #d4edda; -fx-border-color: #c3e6cb; -fx-border-radius: 3;");

                Label freeLabel = new Label("Свободно");
                freeLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #155724;");
                timeSlot.getChildren().add(freeLabel);
            }

            timeGrid.add(timeLabel, 0, row);
            timeGrid.add(timeSlot, 1, row);

            currentTime = currentTime.plusMinutes(30);
            row++;
        }

        panel.getChildren().addAll(header, timeGrid);
        return panel;
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}