package ru.mirea.sport.android;

import org.junit.Test;
import static org.junit.Assert.*;

public class PhoneValidatorTest {
    private boolean isValidPhone(String phone) {
        return phone != null && phone.matches("^\\+?[0-9]{10,15}$");
    }

    @Test
    public void testValidPhone() {
        assertTrue(isValidPhone("+79991112233"));
        assertTrue(isValidPhone("89991112233"));
    }

    @Test
    public void testInvalidPhone() {
        assertFalse(isValidPhone("123"));
        assertFalse(isValidPhone("abc"));
    }
}