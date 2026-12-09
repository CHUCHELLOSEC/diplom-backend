package ru.skypro.homework.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.service.ImageService;
import ru.skypro.homework.service.UserService;

import java.security.Principal;

/**
 * Профиль авторизованного пользователя.
 */
@CrossOrigin(value = "http://localhost:3000")
@RestController
@RequiredArgsConstructor
@Tag(name = "Пользователи", description = "Профиль авторизованного пользователя")
@SecurityRequirement(name = "basicAuth")
public class UserController {

    private final UserService userService;
    private final ImageService imageService;

    @Operation(summary = "Получение информации об авторизованном пользователе", operationId = "getUser")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/users/me")
    public User getUser(Principal principal) {
        return userService.getCurrentUser(principal.getName());
    }

    @Operation(summary = "Обновление информации об авторизованном пользователе", operationId = "updateUser")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PatchMapping("/users/me")
    public UpdateUser updateUser(Principal principal, @Valid @RequestBody UpdateUser updateUser) {
        return userService.updateCurrentUser(principal.getName(), updateUser);
    }

    @Operation(summary = "Обновление аватара авторизованного пользователя", operationId = "updateUserImage")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Файл не передан или не является изображением"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PatchMapping(value = "/users/me/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public void updateUserImage(Principal principal, @RequestPart("image") MultipartFile image) {
        imageService.updateUserImage(principal.getName(), image);
    }

    /** POST — метод из спецификации задания. */
    @Operation(summary = "Обновление пароля", operationId = "setPassword")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пароль изменён"),
            @ApiResponse(responseCode = "400", description = "Новый пароль не прошёл валидацию"),
            @ApiResponse(responseCode = "401", description = "Текущий пароль указан неверно")
    })
    @PostMapping("/users/set_password")
    public void setPassword(Principal principal, @Valid @RequestBody NewPassword newPassword) {
        userService.setPassword(principal.getName(), newPassword);
    }

    /**
     * PATCH — метод, который использует фронтенд из ТЗ (front-react-avito v1.21).
     * Оставлены оба варианта, чтобы выполнить и спецификацию, и требования фронтенда.
     */
    @Operation(summary = "Обновление пароля (используется фронтендом)", operationId = "setPasswordPatch", hidden = true)
    @PatchMapping("/users/set_password")
    public void setPasswordPatch(Principal principal, @Valid @RequestBody NewPassword newPassword) {
        userService.setPassword(principal.getName(), newPassword);
    }
}
