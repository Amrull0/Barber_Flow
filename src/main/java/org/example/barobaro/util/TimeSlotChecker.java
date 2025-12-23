package org.example.barobaro.util;

import org.example.barobaro.dao.AppointmentDAO;
import org.example.barobaro.model.Barber;
import org.example.barobaro.model.Service;
import java.time.LocalDateTime;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

public class TimeSlotChecker {
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();

    public boolean isTimeSlotAvailable(LocalDateTime dateTime, Barber barber, Service service) {
        try {
            return appointmentDAO.isTimeSlotAvailable(dateTime, barber.getId(), service.getDurationMinutes());
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<LocalDateTime> getAvailableTimeSlots(LocalDateTime date, Barber barber, Service service, int startHour, int endHour) {
        List<LocalDateTime> availableSlots = new ArrayList<>();

        for (int hour = startHour; hour < endHour; hour++) {
            for (int minute = 0; minute < 60; minute += 30) { // Слоты каждые 30 минут
                LocalDateTime slot = date.withHour(hour).withMinute(minute).withSecond(0);

                if (slot.isAfter(LocalDateTime.now())) { // Только будущие слоты
                    if (isTimeSlotAvailable(slot, barber, service)) {
                        availableSlots.add(slot);
                    }
                }
            }
        }

        return availableSlots;
    }

    public String checkTimeSlot(LocalDateTime dateTime, Barber barber, Service service) {
        if (dateTime.isBefore(LocalDateTime.now())) {
            return "Нельзя записать на прошедшее время";
        }

        if (dateTime.getHour() < 9 || dateTime.getHour() > 21) {
            return "Барбершоп работает с 9:00 до 21:00";
        }

        if (!isTimeSlotAvailable(dateTime, barber, service)) {
            return "Выбранное время уже занято";
        }

        return "Время доступно";
    }
}