package org.example.barobaro;

import java.sql.*;

public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:barobaro.db";
    private static Connection connection;

    static {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(URL);
            createTables();
            insertSampleData();
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }

    private static void createTables() throws SQLException {
        // Используем обычные строки вместо text blocks
        String[] createTableSQLs = {
                // Таблица клиентов
                "CREATE TABLE IF NOT EXISTS clients (" +
                        "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "    first_name TEXT NOT NULL," +
                        "    last_name TEXT NOT NULL," +
                        "    phone TEXT NOT NULL UNIQUE" +
                        ")",

                // Таблица барберов
                "CREATE TABLE IF NOT EXISTS barbers (" +
                        "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "    first_name TEXT NOT NULL," +
                        "    last_name TEXT NOT NULL," +
                        "    specialization TEXT," +
                        "    is_active INTEGER DEFAULT 1" +
                        ")",

                // Таблица услуг
                "CREATE TABLE IF NOT EXISTS services (" +
                        "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "    name TEXT NOT NULL UNIQUE," +
                        "    price REAL NOT NULL," +
                        "    duration_minutes INTEGER NOT NULL," +
                        "    description TEXT" +
                        ")",

                // Таблица записей - ВСЕ КОЛОНКИ ДОБАВЛЕНЫ
                "CREATE TABLE IF NOT EXISTS appointments (" +
                        "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "    client_id INTEGER NOT NULL," +
                        "    barber_id INTEGER NOT NULL," +
                        "    appointment_date TEXT NOT NULL," +
                        "    total_duration INTEGER DEFAULT 0," +      // ДОБАВЛЕНО
                        "    total_price REAL DEFAULT 0," +            // ДОБАВЛЕНО
                        "    status TEXT DEFAULT 'active'," +
                        "    notes TEXT," +                            // ДОБАВЛЕНО
                        "    created_at TEXT DEFAULT CURRENT_TIMESTAMP," +
                        "    FOREIGN KEY (client_id) REFERENCES clients(id)," +
                        "    FOREIGN KEY (barber_id) REFERENCES barbers(id)" +
                        ")",

                // Таблица связи записей и услуг
                "CREATE TABLE IF NOT EXISTS appointment_services (" +
                        "    appointment_id INTEGER NOT NULL," +
                        "    service_id INTEGER NOT NULL," +
                        "    PRIMARY KEY (appointment_id, service_id)," +
                        "    FOREIGN KEY (appointment_id) REFERENCES appointments(id) ON DELETE CASCADE," +
                        "    FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE" +
                        ")"
        };

        try (Statement stmt = connection.createStatement()) {
            for (String sql : createTableSQLs) {
                stmt.execute(sql);
            }
        }
    }

    private static void insertSampleData() throws SQLException {
        // Проверяем, есть ли уже данные
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM clients")) {
            if (rs.next() && rs.getInt(1) == 0) {
                // Добавляем тестовые данные
                String[] insertSQLs = {
                        // Клиенты
                        "INSERT INTO clients (first_name, last_name, phone) VALUES ('Иван', 'Петров', '+79161234567')",
                        "INSERT INTO clients (first_name, last_name, phone) VALUES ('Алексей', 'Сидоров', '+79162345678')",
                        "INSERT INTO clients (first_name, last_name, phone) VALUES ('Сергей', 'Иванов', '+79163456789')",

                        // Барберы
                        "INSERT INTO barbers (first_name, last_name, specialization) VALUES ('Михаил', 'Кузнецов', 'Мужские стрижки')",
                        "INSERT INTO barbers (first_name, last_name, specialization) VALUES ('Антон', 'Орлов', 'Бритьё и уход')",
                        "INSERT INTO barbers (first_name, last_name, specialization) VALUES ('Дмитрий', 'Соколов', 'Креативные стрижки')",

                        // Услуги
                        "INSERT INTO services (name, price, duration_minutes) VALUES ('Мужская стрижка', 1500, 60)",
                        "INSERT INTO services (name, price, duration_minutes) VALUES ('Стрижка машинкой', 800, 30)",
                        "INSERT INTO services (name, price, duration_minutes) VALUES ('Бритьё опасной бритвой', 1200, 45)",
                        "INSERT INTO services (name, price, duration_minutes) VALUES ('Стрижка бороды', 700, 30)",
                        "INSERT INTO services (name, price, duration_minutes) VALUES ('Комплекс (стрижка+борода)', 2000, 90)",

                        // Записи - с новыми полями
                        "INSERT INTO appointments (client_id, barber_id, appointment_date, total_duration, total_price) VALUES (1, 1, datetime('now', '+1 hour'), 60, 1500)",
                        "INSERT INTO appointments (client_id, barber_id, appointment_date, total_duration, total_price) VALUES (2, 2, datetime('now', '+2 hour'), 45, 1200)"
                };

                for (String sql : insertSQLs) {
                    stmt.execute(sql);
                }

                // Добавляем связи записей с услугами
                String[] appointmentServicesSQLs = {
                        "INSERT INTO appointment_services (appointment_id, service_id) VALUES (1, 1)",
                        "INSERT INTO appointment_services (appointment_id, service_id) VALUES (2, 3)"
                };

                for (String sql : appointmentServicesSQLs) {
                    stmt.execute(sql);
                }
            }
        }
    }

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}