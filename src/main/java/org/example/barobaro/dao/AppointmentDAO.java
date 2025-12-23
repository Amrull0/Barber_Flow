package org.example.barobaro.dao;

import org.example.barobaro.DatabaseConnection;
import org.example.barobaro.model.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {
    private final ClientDAO clientDAO = new ClientDAO();
    private final BarberDAO barberDAO = new BarberDAO();
    private final ServiceDAO serviceDAO = new ServiceDAO();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void addAppointment(Appointment appointment) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Начинаем транзакцию

            // 1. Вставляем запись
            String sql = "INSERT INTO appointments (client_id, barber_id, appointment_date, total_duration, total_price, status, notes) VALUES (?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, appointment.getClient().getId());
            pstmt.setInt(2, appointment.getBarber().getId());
            pstmt.setString(3, appointment.getDateTime().format(formatter));
            pstmt.setInt(4, appointment.getTotalDuration());
            pstmt.setDouble(5, appointment.getTotalPrice());
            pstmt.setString(6, appointment.getStatus());
            pstmt.setString(7, appointment.getNotes());
            pstmt.executeUpdate();

            // 2. Получаем ID новой записи
            ResultSet generatedKeys = pstmt.getGeneratedKeys();
            int appointmentId = -1;
            if (generatedKeys.next()) {
                appointmentId = generatedKeys.getInt(1);
            }

            // 3. Вставляем услуги в связующую таблицу
            if (appointmentId != -1 && appointment.getServices() != null) {
                String linkSql = "INSERT INTO appointment_services (appointment_id, service_id) VALUES (?, ?)";
                PreparedStatement linkStmt = conn.prepareStatement(linkSql);

                for (Service service : appointment.getServices()) {
                    linkStmt.setInt(1, appointmentId);
                    linkStmt.setInt(2, service.getId());
                    linkStmt.addBatch();
                }
                linkStmt.executeBatch();
            }

            conn.commit(); // Коммитим транзакцию

        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
            }
        }
    }

    public void updateAppointment(Appointment appointment) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Обновляем запись
            String sql = "UPDATE appointments SET client_id = ?, barber_id = ?, appointment_date = ?, total_duration = ?, total_price = ?, status = ?, notes = ? WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, appointment.getClient().getId());
            pstmt.setInt(2, appointment.getBarber().getId());
            pstmt.setString(3, appointment.getDateTime().format(formatter));
            pstmt.setInt(4, appointment.getTotalDuration());
            pstmt.setDouble(5, appointment.getTotalPrice());
            pstmt.setString(6, appointment.getStatus());
            pstmt.setString(7, appointment.getNotes());
            pstmt.setInt(8, appointment.getId());
            pstmt.executeUpdate();

            // 2. Удаляем старые связи с услугами
            String deleteSql = "DELETE FROM appointment_services WHERE appointment_id = ?";
            PreparedStatement deleteStmt = conn.prepareStatement(deleteSql);
            deleteStmt.setInt(1, appointment.getId());
            deleteStmt.executeUpdate();

            // 3. Добавляем новые связи с услугами
            if (appointment.getServices() != null) {
                String insertSql = "INSERT INTO appointment_services (appointment_id, service_id) VALUES (?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertSql);

                for (Service service : appointment.getServices()) {
                    insertStmt.setInt(1, appointment.getId());
                    insertStmt.setInt(2, service.getId());
                    insertStmt.addBatch();
                }
                insertStmt.executeBatch();
            }

            conn.commit();

        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
            }
        }
    }

    public void deleteAppointment(int appointmentId) throws SQLException {
        // Каскадное удаление из appointment_services настроено в БД
        String sql = "DELETE FROM appointments WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, appointmentId);
            pstmt.executeUpdate();
        }
    }

    public void cancelAppointment(int appointmentId) throws SQLException {
        String sql = "UPDATE appointments SET status = 'отменен' WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, appointmentId);
            pstmt.executeUpdate();
        }
    }

    public void completeAppointment(int appointmentId) throws SQLException {
        String sql = "UPDATE appointments SET status = 'выполнен' WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, appointmentId);
            pstmt.executeUpdate();
        }
    }

    public List<Appointment> getAllAppointments() throws SQLException {
        List<Appointment> appointments = new ArrayList<>();
        String sql = """
            SELECT a.*, 
                   c.first_name as client_first, c.last_name as client_last, c.phone,
                   b.first_name as barber_first, b.last_name as barber_last, b.specialization
            FROM appointments a
            JOIN clients c ON a.client_id = c.id
            JOIN barbers b ON a.barber_id = b.id
            ORDER BY a.appointment_date DESC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Appointment appointment = mapRowToAppointment(rs);
                loadServicesForAppointment(appointment, conn);
                appointments.add(appointment);
            }
        }
        return appointments;
    }

    public List<Appointment> getAppointmentsByDate(LocalDateTime date) throws SQLException {
        List<Appointment> appointments = new ArrayList<>();
        String dateStr = date.toLocalDate().toString();
        String sql = """
            SELECT a.*, 
                   c.first_name as client_first, c.last_name as client_last, c.phone,
                   b.first_name as barber_first, b.last_name as barber_last, b.specialization
            FROM appointments a
            JOIN clients c ON a.client_id = c.id
            JOIN barbers b ON a.barber_id = b.id
            WHERE DATE(a.appointment_date) = ?
            ORDER BY a.appointment_date
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, dateStr);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Appointment appointment = mapRowToAppointment(rs);
                loadServicesForAppointment(appointment, conn);
                appointments.add(appointment);
            }
        }
        return appointments;
    }

    public List<Appointment> getAppointmentsByBarberAndDate(int barberId, LocalDateTime date) throws SQLException {
        List<Appointment> appointments = new ArrayList<>();
        String dateStr = date.toLocalDate().toString();
        String sql = """
            SELECT a.*, 
                   c.first_name as client_first, c.last_name as client_last, c.phone,
                   b.first_name as barber_first, b.last_name as barber_last, b.specialization
            FROM appointments a
            JOIN clients c ON a.client_id = c.id
            JOIN barbers b ON a.barber_id = b.id
            WHERE a.barber_id = ? AND DATE(a.appointment_date) = ? AND a.status != 'отменен'
            ORDER BY a.appointment_date
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, barberId);
            pstmt.setString(2, dateStr);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Appointment appointment = mapRowToAppointment(rs);
                loadServicesForAppointment(appointment, conn);
                appointments.add(appointment);
            }
        }
        return appointments;
    }

    public boolean isTimeSlotAvailable(LocalDateTime dateTime, int barberId, int totalDurationMinutes) throws SQLException {
        String sql = """
            SELECT COUNT(*) FROM appointments 
            WHERE barber_id = ? 
            AND status != 'отменен'
            AND appointment_date <= datetime(?, '+' || ? || ' minutes')
            AND datetime(appointment_date, '+' || total_duration || ' minutes') >= ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, barberId);
            pstmt.setString(2, dateTime.format(formatter));
            pstmt.setInt(3, totalDurationMinutes);
            pstmt.setString(4, dateTime.format(formatter));

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
        }
        return true;
    }

    private Appointment mapRowToAppointment(ResultSet rs) throws SQLException {
        Appointment appointment = new Appointment();
        appointment.setId(rs.getInt("id"));
        appointment.setStatus(rs.getString("status"));
        appointment.setNotes(rs.getString("notes"));
        appointment.setTotalDuration(rs.getInt("total_duration"));
        appointment.setTotalPrice(rs.getDouble("total_price"));

        // Клиент
        Client client = new Client();
        client.setId(rs.getInt("client_id"));
        client.setFirstName(rs.getString("client_first"));
        client.setLastName(rs.getString("client_last"));
        client.setPhone(rs.getString("phone"));
        appointment.setClient(client);

        // Барбер
        Barber barber = new Barber();
        barber.setId(rs.getInt("barber_id"));
        barber.setFirstName(rs.getString("barber_first"));
        barber.setLastName(rs.getString("barber_last"));
        barber.setSpecialization(rs.getString("specialization"));
        appointment.setBarber(barber);

        // Дата и время
        String dateTimeStr = rs.getString("appointment_date");
        appointment.setDateTime(LocalDateTime.parse(dateTimeStr, formatter));

        return appointment;
    }

    private void loadServicesForAppointment(Appointment appointment, Connection conn) throws SQLException {
        String sql = """
            SELECT s.* FROM services s
            JOIN appointment_services asr ON s.id = asr.service_id
            WHERE asr.appointment_id = ?
            """;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, appointment.getId());
            ResultSet rs = pstmt.executeQuery();

            List<Service> services = new ArrayList<>();
            while (rs.next()) {
                Service service = new Service();
                service.setId(rs.getInt("id"));
                service.setName(rs.getString("name"));
                service.setPrice(rs.getDouble("price"));
                service.setDurationMinutes(rs.getInt("duration_minutes"));
                services.add(service);
            }
            appointment.setServices(services);
        }
    }

    public Appointment getAppointmentById(int id) throws SQLException {
        String sql = """
            SELECT a.*, 
                   c.first_name as client_first, c.last_name as client_last, c.phone,
                   b.first_name as barber_first, b.last_name as barber_last, b.specialization
            FROM appointments a
            JOIN clients c ON a.client_id = c.id
            JOIN barbers b ON a.barber_id = b.id
            WHERE a.id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Appointment appointment = mapRowToAppointment(rs);
                loadServicesForAppointment(appointment, conn);
                return appointment;
            }
        }
        return null;
    }
}