package org.example.barobaro.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Appointment {
    private int id;
    private Client client;
    private Barber barber;
    private List<Service> services = new ArrayList<>();
    private LocalDateTime dateTime;
    private String status; // "запланирован", "выполнен", "отменен"
    private String notes;
    private int totalDuration;
    private double totalPrice;

    // Форматтер для русской даты
    private final DateTimeFormatter russianDateTimeFormatter =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", new Locale("ru"));

    public Appointment() {
        this.status = "запланирован";
    }

    public Appointment(Client client, Barber barber, List<Service> services, LocalDateTime dateTime) {
        this();
        this.client = client;
        this.barber = barber;
        this.services = services != null ? services : new ArrayList<>();
        this.dateTime = dateTime;
        calculateTotals();
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public Barber getBarber() { return barber; }
    public void setBarber(Barber barber) { this.barber = barber; }

    // ЗАМЕНЯЕМ ЭТО:
    // public Service getService() { return service; }
    // public void setService(Service service) { this.service = service; }

    // НА ЭТО:
    public List<Service> getServices() { return services; }
    public void setServices(List<Service> services) {
        this.services = services != null ? services : new ArrayList<>();
        calculateTotals();
    }

    // Добавить одну услугу
    public void addService(Service service) {
        if (service != null) {
            this.services.add(service);
            calculateTotals();
        }
    }

    // Удалить одну услугу
    public void removeService(Service service) {
        this.services.remove(service);
        calculateTotals();
    }

    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    // Новые поля
    public int getTotalDuration() { return totalDuration; }
    public void setTotalDuration(int totalDuration) { this.totalDuration = totalDuration; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    // Метод для расчета общей длительности и стоимости
    private void calculateTotals() {
        this.totalDuration = 0;
        this.totalPrice = 0.0;

        if (services != null && !services.isEmpty()) {
            for (Service service : services) {
                // ИСПРАВЬ ЭТУ СТРОКУ:
                // this.totalDuration += service.getDuration(); // ← НЕПРАВИЛЬНО
                this.totalDuration += service.getDurationMinutes(); // ← ПРАВИЛЬНО

                this.totalPrice += service.getPrice();
            }
        }
    }

    public LocalDateTime getEndTime() {
        if (dateTime != null) {
            return dateTime.plusMinutes(totalDuration); // ← ИСПРАВЛЕНО
        }
        return dateTime;
    }

    public String getFormattedDateTime() {
        if (dateTime != null) {
            return dateTime.format(russianDateTimeFormatter); // "01.01.2023 14:30"
        }
        return "";
    }

    // Получить названия всех услуг через запятую
    public String getServicesNames() {
        if (services == null || services.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < services.size(); i++) {
            sb.append(services.get(i).getName());
            if (i < services.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return client.getFullName() + " → " + barber.getFullName() +
                " (" + getFormattedDateTime() + ") - " + getServicesNames();
    }
}