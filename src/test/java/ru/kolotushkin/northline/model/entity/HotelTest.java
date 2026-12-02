package ru.kolotushkin.northline.model.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HotelTest {
    @Test
    void createsAndUpdatesHotelThroughDomainMethods() {
        Hotel hotel = new Hotel("North Hotel", "Казань", "Улица 1");
        hotel.updateDetails("North Hotel Central", "Казань", "Улица 2");
        assertEquals("North Hotel Central", hotel.getName());
        assertEquals("Улица 2", hotel.getAddress());
    }

    @Test
    void hotelNameCannotBeBlank() {
        assertThrows(IllegalArgumentException.class,
                () -> new Hotel(" ", "Казань", "Улица 1"));
    }

    @Test
    void addingRoomUpdatesBothSidesOfTheRelation() {
        Hotel hotel = new Hotel("North Hotel", "Казань", "Улица 1");
        RoomType type = new RoomType("Стандарт", "Базовый номер");
        Room room = new Room("101", type, 2, new BigDecimal("4200.00"));
        hotel.addRoom(room);
        assertEquals(hotel, room.getHotel());
        assertEquals(1, hotel.getRooms().size());
    }
}
