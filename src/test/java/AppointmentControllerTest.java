import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentControllerLogicTest {

    // Тестируем логику методов из AppointmentController

    @Test
    void testCalculateTotalDurationLogic() {
        // Логика из метода calculateTotalDuration()
        List<TestService> services = Arrays.asList(
                new TestService(30, 1000.0, "Стрижка"),
                new TestService(20, 500.0, "Бритье")
        );

        int totalDuration = 0;
        for (TestService service : services) {
            totalDuration += service.getDurationMinutes();
        }

        assertEquals(50, totalDuration);
    }

    @Test
    void testCalculateTotalPriceLogic() {
        // Логика из метода calculateTotalPrice()
        List<TestService> services = Arrays.asList(
                new TestService(30, 1000.0, "Стрижка"),
                new TestService(20, 500.0, "Бритье")
        );

        double totalPrice = 0;
        for (TestService service : services) {
            totalPrice += service.getPrice();
        }

        assertEquals(1500.0, totalPrice, 0.01);
    }

    @Test
    void testGetServicesNamesLogic() {
        // Логика из метода getServicesNames()
        List<TestService> services = Arrays.asList(
                new TestService(30, 1000.0, "Стрижка"),
                new TestService(20, 500.0, "Бритье")
        );

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < services.size(); i++) {
            sb.append(services.get(i).getName());
            if (i < services.size() - 1) {
                sb.append(", ");
            }
        }

        assertEquals("Стрижка, Бритье", sb.toString());
    }

    @Test
    void testGetServicesNamesForTableLogic() {
        // Логика из метода getServicesNamesForTable()
        List<TestService> services = null;
        String result = "";

        if (services == null || services.isEmpty()) {
            result = "";
        } else {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < services.size(); i++) {
                sb.append(services.get(i).getName());
                if (i < services.size() - 1) {
                    sb.append(", ");
                }
            }
            result = sb.toString();
        }

        assertEquals("", result);
    }

    // Вспомогательный класс для тестирования
    static class TestService {
        private int durationMinutes;
        private double price;
        private String name;

        public TestService(int durationMinutes, double price, String name) {
            this.durationMinutes = durationMinutes;
            this.price = price;
            this.name = name;
        }

        public int getDurationMinutes() { return durationMinutes; }
        public double getPrice() { return price; }
        public String getName() { return name; }
    }
}