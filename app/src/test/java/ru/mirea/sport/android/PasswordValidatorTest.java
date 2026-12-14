package ru.mirea.sport.android;

import org.junit.Test;
import static org.junit.Assert.*;

public class PasswordValidatorTest {
    private boolean isValidPassword(String pass) {
        return pass != null && pass.length() >= 8;
    }

    @Test
    public void testValidPassword() {
        assertTrue(isValidPassword("SuperPass123"));
    }

    @Test
    public void testShortPassword() {
        assertFalse(isValidPassword("Pass12"));
    }
}