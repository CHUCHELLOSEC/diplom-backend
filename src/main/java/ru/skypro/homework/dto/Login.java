package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Данные для авторизации пользователя.
 */
@Data
@Schema(description = "Учетные данные для входа")
public class Login {

    @Schema(description = "логин", example = "user@mail.ru", minLength = 4, maxLength = 32)
    @NotBlank(message = "Логин не может быть пустым")
    @Size(min = 4, max = 32, message = "Логин должен содержать от 4 до 32 символов")
    private String username;

    @Schema(description = "пароль", example = "password123", minLength = 8, maxLength = 16)
    @NotBlank(message = "Пароль не может быть пустым")
    @Size(min = 8, max = 16, message = "Пароль должен содержать от 8 до 16 символов")
    private String password;
}
