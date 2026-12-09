package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import ru.skypro.homework.entity.Role;

/**
 * Информация об авторизованном пользователе.
 */
@Data
@Schema(description = "Информация о пользователе")
public class User {

    @Schema(description = "id пользователя", example = "1")
    private Integer id;

    @Schema(description = "логин пользователя", example = "user@mail.ru")
    private String email;

    @Schema(description = "имя пользователя", example = "Иван")
    private String firstName;

    @Schema(description = "фамилия пользователя", example = "Иванов")
    private String lastName;

    @Schema(description = "телефон пользователя", example = "+7 900 123-45-67")
    private String phone;

    @Schema(description = "роль пользователя", example = "USER", allowableValues = {"USER", "ADMIN"})
    private Role role;

    @Schema(description = "ссылка на аватар пользователя", example = "/users/image/1")
    private String image;
}
