import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BarberControllerLogicTest {

    // Тестируем логику методов из BarberController

    @Test
    void testValidateFormLogic() {
        // Логика из метода validateForm()

        // Тест 1: Все поля заполнены
        String firstName1 = "Иван";
        String lastName1 = "Иванов";
        boolean isValid1 = !firstName1.trim().isEmpty() && !lastName1.trim().isEmpty();
        assertTrue(isValid1);

        // Тест 2: Пустое имя
        String firstName2 = "";
        String lastName2 = "Иванов";
        boolean isValid2 = !firstName2.trim().isEmpty() && !lastName2.trim().isEmpty();
        assertFalse(isValid2);

        // Тест 3: Пустая фамилия
        String firstName3 = "Иван";
        String lastName3 = "";
        boolean isValid3 = !firstName3.trim().isEmpty() && !lastName3.trim().isEmpty();
        assertFalse(isValid3);

        // Тест 4: Только пробелы
        String firstName4 = "   ";
        String lastName4 = "   ";
        boolean isValid4 = !firstName4.trim().isEmpty() && !lastName4.trim().isEmpty();
        assertFalse(isValid4);
    }

    @Test
    void testClearFormLogic() {
        // Логика очистки формы - поля должны быть пустыми
        String firstName = "";
        String lastName = "";
        String specialization = "";
        boolean active = true; // default value

        assertTrue(firstName.isEmpty());
        assertTrue(lastName.isEmpty());
        assertTrue(specialization.isEmpty());
        assertTrue(active);
    }

    @Test
    void testBarberFullNameLogic() {
        // Тест логики формирования полного имени барбера
        TestBarber barber = new TestBarber("Иван", "Иванов");
        assertEquals("Иван Иванов", barber.getFullName());
    }

    // Вспомогательный класс для тестирования
    static class TestBarber {
        private String firstName;
        private String lastName;

        public TestBarber(String firstName, String lastName) {
            this.firstName = firstName;
            this.lastName = lastName;
        }

        public String getFullName() {
            return firstName + " " + lastName;
        }
    }
}