package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import ru.skypro.homework.entity.Role;

/**
 * Данные для регистрации пользователя.
 */
@Data
@Schema(description = "Данные нового пользователя")
public class Register {

    private static final String PHONE_REGEXP =
            "\\+7\\s?\\(?\\d{3}\\)?\\s?\\d{3}-?\\d{2}-?\\d{2}";

    @Schema(description = "логин", example = "user@mail.ru", minLength = 4, maxLength = 32)
    @NotBlank(message = "Логин не может быть пустым")
    @Size(min = 4, max = 32, message = "Логин должен содержать от 4 до 32 символов")
    private String username;

    @Schema(description = "пароль", example = "password123", minLength = 8, maxLength = 16)
    @NotBlank(message = "Пароль не может быть пустым")
    @Size(min = 8, max = 16, message = "Пароль должен содержать от 8 до 16 символов")
    private String password;

    @Schema(description = "имя пользователя", example = "Иван", minLength = 2, maxLength = 16)
    @NotBlank(message = "Имя не может быть пустым")
    @Size(min = 2, max = 16, message = "Имя должно содержать от 2 до 16 символов")
    private String firstName;

    @Schema(description = "фамилия пользователя", example = "Иванов", minLength = 2, maxLength = 16)
    @NotBlank(message = "Фамилия не может быть пустой")
    @Size(min = 2, max = 16, message = "Фамилия должна содержать от 2 до 16 символов")
    private String lastName;

    @Schema(description = "телефон пользователя", example = "+7 900 123-45-67")
    @NotBlank(message = "Телефон не может быть пустым")
    @Pattern(regexp = PHONE_REGEXP, message = "Телефон должен быть в формате +7 900 123-45-67")
    private String phone;

    @Schema(description = "роль пользователя", example = "USER", allowableValues = {"USER", "ADMIN"})
    @NotNull(message = "Роль должна быть указана")
    private Role role;
}
