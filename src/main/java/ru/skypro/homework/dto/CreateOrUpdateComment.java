package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Данные для создания и обновления комментария.
 */
@Data
@Schema(description = "Текст комментария")
public class CreateOrUpdateComment {

    @Schema(description = "текст комментария", example = "Отличная вещь, беру!", minLength = 8, maxLength = 64)
    @NotBlank(message = "Текст комментария не может быть пустым")
    @Size(min = 8, max = 64, message = "Текст комментария должен содержать от 8 до 64 символов")
    private String text;
}
