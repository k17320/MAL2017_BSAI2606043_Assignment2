package com.example.sharedoffice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.sharedoffice.crud.CrudUser;
import com.example.sharedoffice.crud.CrudValidator;
import com.example.sharedoffice.util.PasswordHasher;
import com.example.sharedoffice.util.ReminderFormatter;

import org.junit.Test;

public class CrudValidatorTest {
    private CrudUser user(String username, String password, String email, String contact, String type) {
        return new CrudUser("", username, password, "John", "Doe", email, contact, type);
    }

    @Test
    public void validUserPasses() {
        assertNull(CrudValidator.validate(user("john_doe", "test", "john.doe@example.com", "1234567890", "student"), true));
    }

    @Test
    public void badFieldsAreRejected() {
        assertTrue(CrudValidator.validate(user("jd", "test", "a@b.com", "1234567890", "student"), true) != null);          // short username
        assertTrue(CrudValidator.validate(user("john doe", "test", "a@b.com", "1234567890", "student"), true) != null);   // space
        assertTrue(CrudValidator.validate(user("john_doe", "abc", "a@b.com", "1234567890", "student"), true) != null);    // short password
        assertTrue(CrudValidator.validate(user("john_doe", "test", "not-an-email", "1234567890", "student"), true) != null);
        assertTrue(CrudValidator.validate(user("john_doe", "test", "a@b.com", "12ab", "student"), true) != null);
        assertTrue(CrudValidator.validate(user("john_doe", "test", "a@b.com", "1234567890", "hacker"), true) != null);   // unknown type
    }

    @Test
    public void blankPasswordIsAllowedWhenEditing() {
        assertNull(CrudValidator.validate(user("john_doe", "", "a@b.com", "1234567890", "staff"), false));
        assertTrue(CrudValidator.validate(user("john_doe", "", "a@b.com", "1234567890", "staff"), true) != null);
    }

    @Test
    public void studentIdCannotChangeTheUrl() {
        assertTrue(CrudValidator.isValidStudentId("student_123"));
        assertFalse(CrudValidator.isValidStudentId(""));
        assertFalse(CrudValidator.isValidStudentId(null));
        assertFalse(CrudValidator.isValidStudentId("../admin"));
        assertFalse(CrudValidator.isValidStudentId("a/b"));
        assertFalse(CrudValidator.isValidStudentId("id?x=1"));
    }

    @Test
    public void passwordsAreHashedAndSalted() {
        String salt = PasswordHasher.newSalt();
        String hash = PasswordHasher.hash("password123", salt);
        assertTrue(PasswordHasher.matches("password123", salt, hash));
        assertFalse(PasswordHasher.matches("password124", salt, hash));
        assertFalse(hash.contains("password123"));
        assertFalse(hash.equals(PasswordHasher.hash("password123", PasswordHasher.newSalt())));   // different salt, different hash
    }

    @Test
    public void reminderTextIsReadable() {
        long now = 1_000_000_000L;
        assertEquals("Starts in 30 min", ReminderFormatter.countdown(now + 30 * 60_000, now + 90 * 60_000, now));
        assertEquals("Starts in 2 h 15 min", ReminderFormatter.countdown(now + 135 * 60_000, now + 200 * 60_000, now));
        assertEquals("Starts in 2 days", ReminderFormatter.countdown(now + 48 * 3_600_000L, now + 49 * 3_600_000L, now));
        assertEquals("Starting now", ReminderFormatter.countdown(now + 10_000, now + 3_600_000, now));
        assertEquals("In progress, ends in 20 min", ReminderFormatter.countdown(now - 40 * 60_000, now + 20 * 60_000, now));
    }
}
