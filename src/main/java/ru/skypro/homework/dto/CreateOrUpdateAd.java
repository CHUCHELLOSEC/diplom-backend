package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Данные для создания и обновления объявления.
 */
@Data
@Schema(description = "Данные объявления")
public class CreateOrUpdateAd {

    @Schema(description = "заголовок объявления", example = "Велосипед", minLength = 4, maxLength = 32)
    @NotBlank(message = "Заголовок не может быть пустым")
    @Size(min = 4, max = 32, message = "Заголовок должен содержать от 4 до 32 символов")
    private String title;

    @Schema(description = "цена объявления", example = "15000", minimum = "0", maximum = "10000000")
    @NotNull(message = "Цена должна быть указана")
    @Min(value = 0, message = "Цена не может быть отрицательной")
    @Max(value = 10_000_000, message = "Цена не может превышать 10 000 000")
    private Integer price;

    @Schema(description = "описание объявления", example = "Почти новый, 2023 год", minLength = 8, maxLength = 64)
    @NotBlank(message = "Описание не может быть пустым")
    @Size(min = 8, max = 64, message = "Описание должно содержать от 8 до 64 символов")
    private String description;
}
