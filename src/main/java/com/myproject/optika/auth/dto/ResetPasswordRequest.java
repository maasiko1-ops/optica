package com.myproject.optika.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @NotBlank(message = "Токен обязателен")
        String token,

        @NotBlank(message = "Пароль обязателен")
        @Size(min = 8, message = "Пароль должен быть не менее 8 символов")
        String newPassword
) {}