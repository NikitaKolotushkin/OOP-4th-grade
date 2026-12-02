package ru.kolotushkin.northline.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HotelRequest(
        @NotBlank(message = "Введите название отеля") @Size(max = 120, message = "Название отеля — до 120 символов") String name,
        @NotBlank(message = "Введите город") @Size(max = 100, message = "Название города — до 100 символов") String city,
        @NotBlank(message = "Введите адрес") @Size(max = 200, message = "Адрес — до 200 символов") String address
) { }
