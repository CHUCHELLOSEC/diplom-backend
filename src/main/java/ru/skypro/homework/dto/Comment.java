package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Комментарий к объявлению.
 */
@Data
@Schema(description = "Комментарий")
public class Comment {

    @Schema(description = "id автора комментария", example = "1")
    private Integer author;

    @Schema(description = "ссылка на аватар автора комментария", example = "/users/image/1")
    private String authorImage;

    @Schema(description = "имя создателя комментария", example = "Иван")
    private String authorFirstName;

    @Schema(description = "дата и время создания комментария в миллисекундах с 00:00:00 01.01.1970",
            example = "1700000000000")
    private Long createdAt;

    @Schema(description = "id комментария", example = "1")
    private Integer pk;

    @Schema(description = "текст комментария", example = "Отличная вещь, беру!")
    private String text;
}
