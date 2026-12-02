package ru.kolotushkin.northline.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RoomTypeRequest(
        @NotBlank(message = "Введите название типа номера") @Size(max = 60, message = "Название типа — до 60 символов") String name,
        @Size(max = 300, message = "Описание типа — до 300 символов") String description
) { }
