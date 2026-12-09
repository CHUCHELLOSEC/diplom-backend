package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Данные для обновления профиля пользователя.
 * Все поля необязательные: обновляются только те, что переданы.
 */
@Data
@Schema(description = "Новые данные профиля")
public class UpdateUser {

    private static final String PHONE_REGEXP =
            "\\+7\\s?\\(?\\d{3}\\)?\\s?\\d{3}-?\\d{2}-?\\d{2}";

    @Schema(description = "имя пользователя", example = "Иван", minLength = 3, maxLength = 10)
    @Size(min = 3, max = 10, message = "Имя должно содержать от 3 до 10 символов")
    private String firstName;

    @Schema(description = "фамилия пользователя", example = "Иванов", minLength = 3, maxLength = 10)
    @Size(min = 3, max = 10, message = "Фамилия должна содержать от 3 до 10 символов")
    private String lastName;

    @Schema(description = "телефон пользователя", example = "+7 900 123-45-67")
    @Pattern(regexp = PHONE_REGEXP, message = "Телефон должен быть в формате +7 900 123-45-67")
    private String phone;
}
