package org.example.barobaro.dao;

import org.example.barobaro.DatabaseConnection;
import org.example.barobaro.model.Service;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceDAO {

    public void addService(Service service) throws SQLException {
        String sql = "INSERT INTO services (name, price, duration_minutes, description) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, service.getName());
            pstmt.setDouble(2, service.getPrice());
            pstmt.setInt(3, service.getDurationMinutes());
            pstmt.setString(4, service.getDescription());
            pstmt.executeUpdate();
        }
    }

    public void updateService(Service service) throws SQLException {
        String sql = "UPDATE services SET name = ?, price = ?, duration_minutes = ?, description = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, service.getName());
            pstmt.setDouble(2, service.getPrice());
            pstmt.setInt(3, service.getDurationMinutes());
            pstmt.setString(4, service.getDescription());
            pstmt.setInt(5, service.getId());
            pstmt.executeUpdate();
        }
    }

    public void deleteService(int serviceId) throws SQLException {
        String sql = "DELETE FROM services WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, serviceId);
            pstmt.executeUpdate();
        }
    }

    public List<Service> getAllServices() throws SQLException {
        List<Service> services = new ArrayList<>();
        String sql = "SELECT * FROM services ORDER BY name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Service service = new Service();
                service.setId(rs.getInt("id"));
                service.setName(rs.getString("name"));
                service.setPrice(rs.getDouble("price"));
                service.setDurationMinutes(rs.getInt("duration_minutes"));
                service.setDescription(rs.getString("description"));
                services.add(service);
            }
        }
        return services;
    }

    public Service getServiceById(int id) throws SQLException {
        String sql = "SELECT * FROM services WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Service service = new Service();
                service.setId(rs.getInt("id"));
                service.setName(rs.getString("name"));
                service.setPrice(rs.getDouble("price"));
                service.setDurationMinutes(rs.getInt("duration_minutes"));
                service.setDescription(rs.getString("description"));
                return service;
            }
        }
        return null;
    }
}