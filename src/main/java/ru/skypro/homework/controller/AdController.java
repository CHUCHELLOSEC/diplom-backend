package ru.skypro.homework.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.service.AdService;
import ru.skypro.homework.service.ImageService;
import ru.skypro.homework.util.ImageResponse;

import java.security.Principal;

/**
 * Объявления: список, создание, просмотр, обновление, удаление и картинка.
 */
@CrossOrigin(value = "http://localhost:3000")
@RestController
@RequiredArgsConstructor
@Tag(name = "Объявления", description = "Работа с объявлениями")
@SecurityRequirement(name = "basicAuth")
public class AdController {

    private final AdService adService;
    private final ImageService imageService;

    @Operation(summary = "Получение всех объявлений", operationId = "getAllAds")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "OK"))
    @GetMapping("/ads")
    public Ads getAllAds() {
        return adService.getAllAds();
    }

    @Operation(summary = "Добавление объявления", operationId = "addAd")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Объявление создано"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PostMapping(value = "/ads", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Ad> addAd(
            Principal principal,
            @RequestPart("properties") @Valid CreateOrUpdateAd properties,
            @RequestPart("image") MultipartFile image) {
        Ad ad = adService.addAd(principal.getName(), properties, image);
        return ResponseEntity.status(HttpStatus.CREATED).body(ad);
    }

    @Operation(summary = "Получение объявлений авторизованного пользователя", operationId = "getAdsMe")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/ads/me")
    public Ads getMyAds(Principal principal) {
        return adService.getMyAds(principal.getName());
    }

    @Operation(summary = "Получение информации об объявлении", operationId = "getAds")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Объявление не найдено")
    })
    @GetMapping("/ads/{id}")
    public ExtendedAd getAd(
            @Parameter(description = "id объявления") @PathVariable("id") Integer id) {
        return adService.getAd(id);
    }

    @Operation(summary = "Обновление информации об объявлении", operationId = "updateAds")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Объявление не найдено")
    })
    @PatchMapping("/ads/{id}")
    public Ad updateAd(
            Principal principal,
            @Parameter(description = "id объявления") @PathVariable("id") Integer id,
            @Valid @RequestBody CreateOrUpdateAd properties) {
        return adService.updateAd(principal.getName(), id, properties);
    }

    @Operation(summary = "Удаление объявления", operationId = "removeAd")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Объявление удалено"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Объявление не найдено")
    })
    @DeleteMapping("/ads/{id}")
    public ResponseEntity<Void> removeAd(
            Principal principal,
            @Parameter(description = "id объявления") @PathVariable("id") Integer id) {
        adService.deleteAd(principal.getName(), id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Обновление картинки объявления", operationId = "updateImage")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Картинка обновлена"),
            @ApiResponse(responseCode = "400", description = "Файл не передан или не является изображением"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Объявление не найдено")
    })
    @PatchMapping(value = "/ads/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> updateImage(
            Principal principal,
            @Parameter(description = "id объявления") @PathVariable("id") Integer id,
            @RequestPart("image") MultipartFile image) {
        imageService.updateAdImage(principal.getName(), id, image);
        return ImageResponse.of(imageService.getAdImage(id));
    }
}
