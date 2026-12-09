package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Обёртка над списком объявлений, возвращаемая API.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Список объявлений")
public class Ads {

    @Schema(description = "общее количество объявлений", example = "3")
    private Integer count;

    @Schema(description = "объявления")
    private List<Ad> results = new ArrayList<>();
}
