package ru.kolotushkin.northline.model.dto;

import ru.kolotushkin.northline.model.entity.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BookingResponse(
        Long bookingId,
        Long clientId,
        String clientName,
        Long roomId,
        String roomNumber,
        String hotelName,
        LocalDate checkIn,
        LocalDate checkOut,
        long nights,
        int guestCount,
        BigDecimal pricePerNight,
        BigDecimal total,
        BookingStatus status,
        LocalDateTime createdAt
) { }
