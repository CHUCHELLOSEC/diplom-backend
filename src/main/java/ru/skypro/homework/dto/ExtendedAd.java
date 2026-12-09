package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Подробная информация об объявлении (страница объявления).
 */
@Data
@Schema(description = "Расширенная информация об объявлении")
public class ExtendedAd {

    @Schema(description = "id объявления", example = "1")
    private Integer pk;

    @Schema(description = "имя автора объявления", example = "Иван")
    private String authorFirstName;

    @Schema(description = "фамилия автора объявления", example = "Иванов")
    private String authorLastName;

    @Schema(description = "описание объявления", example = "Почти новый, 2023 год")
    private String description;

    @Schema(description = "логин автора объявления", example = "user@mail.ru")
    private String email;

    @Schema(description = "ссылка на картинку объявления", example = "/ads/image/1")
    private String image;

    @Schema(description = "телефон автора объявления", example = "+7 900 123-45-67")
    private String phone;

    @Schema(description = "цена объявления", example = "15000")
    private Integer price;

    @Schema(description = "заголовок объявления", example = "Велосипед")
    private String title;
}
