package com.driveease.user;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserServiceApplicationTests {

    @Test
    void additionShouldReturnCorrectResult() {
        int result = 10 + 20;

        assertEquals(30, result);
    }

    @Test
    void validEmailShouldContainAtSymbol() {
        String email = "student@example.com";

        assertTrue(email.contains("@"));
    }
}