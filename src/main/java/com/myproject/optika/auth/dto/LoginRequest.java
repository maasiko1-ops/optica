package com.myproject.optika.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Email или телефон обязателен")
        String login,

        @NotBlank(message = "Пароль обязателен")
        String password
) {}