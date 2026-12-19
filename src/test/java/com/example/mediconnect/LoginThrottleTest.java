package com.example.mediconnect;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LoginThrottleTest {
    @Test
    void blocksAfterFiveWrongPasswords() {
        LoginThrottle t = new LoginThrottle();
        for (int i = 0; i < 4; i++) t.recordFailure("a@x.com");
        assertFalse(t.isBlocked("a@x.com"));
        t.recordFailure("a@x.com");
        assertTrue(t.isBlocked("a@x.com"));
    }

    @Test
    void otherEmailsAreNotAffected() {
        LoginThrottle t = new LoginThrottle();
        for (int i = 0; i < 5; i++) t.recordFailure("a@x.com");
        assertFalse(t.isBlocked("b@x.com"));
    }

    @Test
    void successfulLoginClearsTheCount() {
        LoginThrottle t = new LoginThrottle();
        for (int i = 0; i < 5; i++) t.recordFailure("a@x.com");
        t.reset("a@x.com");
        assertFalse(t.isBlocked("a@x.com"));
    }
}
