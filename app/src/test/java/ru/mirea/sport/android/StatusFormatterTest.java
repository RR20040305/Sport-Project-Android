package ru.mirea.sport.android;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusFormatterTest {
    private String formatStatus(String status) {
        if (status == null) return "";
        switch (status) {
            case "CREATED": return "Создано";
            case "CONFIRMED": return "Подтверждено";
            case "COMPLETED": return "Завершено";
            case "CANCELLED": return "Отменено";
            default: return status;
        }
    }

    @Test
    public void testStatusTranslation() {
        assertEquals("Создано", formatStatus("CREATED"));
        assertEquals("Отменено", formatStatus("CANCELLED"));
        assertEquals("Неизвестно", formatStatus("Неизвестно"));
    }
}