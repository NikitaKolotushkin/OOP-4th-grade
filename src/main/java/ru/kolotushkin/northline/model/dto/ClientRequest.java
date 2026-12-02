package ru.kolotushkin.northline.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClientRequest(
        @NotBlank(message = "Введите имя клиента") @Size(max = 120, message = "Имя клиента — до 120 символов") String fullName,
        @NotBlank(message = "Введите email") @Email(message = "Введите корректный email") @Size(max = 160, message = "Email — до 160 символов") String email
) { }
