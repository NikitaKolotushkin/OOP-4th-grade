package ru.kolotushkin.northline.model.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RoomTypeTest {
    @Test
    void createsAndUpdatesType() {
        RoomType type = new RoomType("Стандарт", "Просто и удобно");
        type.updateDetails("Комфорт", "Чуть больше места");
        assertEquals("Комфорт", type.getName());
        assertEquals("Чуть больше места", type.getDescription());
    }

    @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class, () -> new RoomType(" ", "Описание"));
    }
}
