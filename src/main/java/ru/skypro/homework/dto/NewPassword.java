package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Данные для смены пароля.
 */
@Data
@Schema(description = "Текущий и новый пароль")
public class NewPassword {

    @Schema(description = "текущий пароль", example = "password123", minLength = 8, maxLength = 16)
    @NotBlank(message = "Текущий пароль не может быть пустым")
    @Size(min = 8, max = 16, message = "Текущий пароль должен содержать от 8 до 16 символов")
    private String currentPassword;

    @Schema(description = "новый пароль", example = "newPassword123", minLength = 8, maxLength = 16)
    @NotBlank(message = "Новый пароль не может быть пустым")
    @Size(min = 8, max = 16, message = "Новый пароль должен содержать от 8 до 16 символов")
    private String newPassword;
}
