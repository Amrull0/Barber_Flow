package org.example.barobaro.dao;

import org.example.barobaro.DatabaseConnection;
import org.example.barobaro.model.Barber;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BarberDAO {

    public void addBarber(Barber barber) throws SQLException {
        String sql = "INSERT INTO barbers (first_name, last_name, specialization) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, barber.getFirstName());
            pstmt.setString(2, barber.getLastName());
            pstmt.setString(3, barber.getSpecialization());
            pstmt.executeUpdate();
        }
    }

    public void updateBarber(Barber barber) throws SQLException {
        String sql = "UPDATE barbers SET first_name = ?, last_name = ?, specialization = ?, is_active = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, barber.getFirstName());
            pstmt.setString(2, barber.getLastName());
            pstmt.setString(3, barber.getSpecialization());
            pstmt.setInt(4, barber.isActive() ? 1 : 0);
            pstmt.setInt(5, barber.getId());
            pstmt.executeUpdate();
        }
    }

    public void deleteBarber(int barberId) throws SQLException {
        String sql = "DELETE FROM barbers WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, barberId);
            pstmt.executeUpdate();
        }
    }

    public List<Barber> getAllBarbers() throws SQLException {
        List<Barber> barbers = new ArrayList<>();
        String sql = "SELECT * FROM barbers WHERE is_active = 1 ORDER BY last_name, first_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Barber barber = new Barber();
                barber.setId(rs.getInt("id"));
                barber.setFirstName(rs.getString("first_name"));
                barber.setLastName(rs.getString("last_name"));
                barber.setSpecialization(rs.getString("specialization"));
                barber.setActive(rs.getInt("is_active") == 1);
                barbers.add(barber);
            }
        }
        return barbers;
    }

    public List<Barber> getAllBarbersIncludingInactive() throws SQLException {
        List<Barber> barbers = new ArrayList<>();
        String sql = "SELECT * FROM barbers ORDER BY is_active DESC, last_name, first_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Barber barber = new Barber();
                barber.setId(rs.getInt("id"));
                barber.setFirstName(rs.getString("first_name"));
                barber.setLastName(rs.getString("last_name"));
                barber.setSpecialization(rs.getString("specialization"));
                barber.setActive(rs.getInt("is_active") == 1);
                barbers.add(barber);
            }
        }
        return barbers;
    }

    public Barber getBarberById(int id) throws SQLException {
        String sql = "SELECT * FROM barbers WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Barber barber = new Barber();
                barber.setId(rs.getInt("id"));
                barber.setFirstName(rs.getString("first_name"));
                barber.setLastName(rs.getString("last_name"));
                barber.setSpecialization(rs.getString("specialization"));
                barber.setActive(rs.getInt("is_active") == 1);
                return barber;
            }
        }
        return null;
    }
}