package ru.skypro.homework.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import ru.skypro.homework.service.ImageService;
import ru.skypro.homework.util.ImageResponse;

/**
 * Отдача картинок объявлений и аватарок пользователей.
 * <p>
 * Пути этих эндпоинтов не описаны в OpenAPI-спецификации: фронтенд берёт готовую
 * ссылку из полей {@code image} DTO и запрашивает её, конкатенируя с адресом сервера.
 */
@CrossOrigin(value = "http://localhost:3000")
@RestController
@RequiredArgsConstructor
@Tag(name = "Картинки", description = "Получение картинок объявлений и аватарок")
public class ImageController {

    private final ImageService imageService;

    @Operation(summary = "Получение аватара пользователя", operationId = "getUserImage")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "404", description = "Аватар не загружен")
    })
    @GetMapping("/users/image/{id}")
    public ResponseEntity<byte[]> getUserImage(
            @Parameter(description = "id пользователя") @PathVariable("id") Integer id) {
        return ImageResponse.of(imageService.getUserImage(id));
    }

    @Operation(summary = "Получение картинки объявления", operationId = "getAdImage")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "404", description = "Картинка не загружена")
    })
    @GetMapping("/ads/image/{id}")
    public ResponseEntity<byte[]> getAdImage(
            @Parameter(description = "id объявления") @PathVariable("id") Integer id) {
        return ImageResponse.of(imageService.getAdImage(id));
    }
}
