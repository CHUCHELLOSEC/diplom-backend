package ru.skypro.homework.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.service.CommentService;

import java.security.Principal;

/**
 * Комментарии к объявлениям.
 */
@CrossOrigin(value = "http://localhost:3000")
@RestController
@RequiredArgsConstructor
@Tag(name = "Комментарии", description = "Работа с комментариями")
@SecurityRequirement(name = "basicAuth")
public class CommentController {

    private final CommentService commentService;

    @Operation(summary = "Получение комментариев объявления", operationId = "getComments")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Объявление не найдено")
    })
    @GetMapping("/ads/{id}/comments")
    public Comments getComments(
            @Parameter(description = "id объявления") @PathVariable("id") Integer id) {
        return commentService.getComments(id);
    }

    @Operation(summary = "Добавление комментария к объявлению", operationId = "addComment")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Комментарий добавлен"),
            @ApiResponse(responseCode = "400", description = "Некорректный текст комментария"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Объявление не найдено")
    })
    @PostMapping("/ads/{id}/comments")
    public Comment addComment(
            Principal principal,
            @Parameter(description = "id объявления") @PathVariable("id") Integer id,
            @Valid @RequestBody CreateOrUpdateComment createOrUpdateComment) {
        return commentService.addComment(principal.getName(), id, createOrUpdateComment);
    }

    @Operation(summary = "Обновление комментария", operationId = "updateComment")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Некорректный текст комментария"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Комментарий не найден")
    })
    @PatchMapping("/ads/{adId}/comments/{commentId}")
    public Comment updateComment(
            Principal principal,
            @Parameter(description = "id объявления") @PathVariable("adId") Integer adId,
            @Parameter(description = "id комментария") @PathVariable("commentId") Integer commentId,
            @Valid @RequestBody CreateOrUpdateComment createOrUpdateComment) {
        return commentService.updateComment(principal.getName(), adId, commentId, createOrUpdateComment);
    }

    @Operation(summary = "Удаление комментария", operationId = "deleteComment")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Комментарий удалён"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Комментарий не найден")
    })
    @DeleteMapping("/ads/{adId}/comments/{commentId}")
    public void deleteComment(
            Principal principal,
            @Parameter(description = "id объявления") @PathVariable("adId") Integer adId,
            @Parameter(description = "id комментария") @PathVariable("commentId") Integer commentId) {
        commentService.deleteComment(principal.getName(), adId, commentId);
    }
}
