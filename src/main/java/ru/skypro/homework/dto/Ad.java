package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Краткая информация об объявлении (для списков).
 */
@Data
@Schema(description = "Объявление")
public class Ad {

    @Schema(description = "id автора объявления", example = "1")
    private Integer author;

    @Schema(description = "ссылка на картинку объявления", example = "/ads/image/1")
    private String image;

    @Schema(description = "id объявления", example = "1")
    private Integer pk;

    @Schema(description = "цена объявления", example = "15000")
    private Integer price;

    @Schema(description = "заголовок объявления", example = "Велосипед")
    private String title;
}
