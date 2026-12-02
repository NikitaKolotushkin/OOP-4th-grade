package ru.kolotushkin.northline.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record RoomRequest(
        @NotNull(message = "Укажите отель") Long hotelId,
        @NotBlank(message = "Укажите номер комнаты") @Size(max = 20, message = "Номер комнаты — до 20 символов") String number,
        @NotNull(message = "Укажите тип номера") Long roomTypeId,
        @Positive(message = "Вместимость должна быть больше нуля") int capacity,
        @NotNull(message = "Укажите цену")
        @DecimalMin(value = "0.01", message = "Цена должна быть больше нуля") BigDecimal pricePerNight
) { }
