package ru.kolotushkin.northline.model.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClientTest {
    @Test
    void normalizesEmailAndCanUpdateDetails() {
        Client client = new Client("Иван Петров", "IVAN@EXAMPLE.COM");
        assertEquals("ivan@example.com", client.getEmail());
        client.updateDetails("Иван Петров", "ivan.petrov@example.com");
        assertEquals("ivan.petrov@example.com", client.getEmail());
    }

    @Test
    void rejectsInvalidEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> new Client("Иван Петров", "not-an-email"));
    }

    @Test
    void rejectsBlankClientName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Client(" ", "ivan@example.com"));
    }
}
