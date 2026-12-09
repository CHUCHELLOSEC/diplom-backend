package ru.skypro.homework.service;

import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;

/**
 * Работа с комментариями к объявлениям.
 */
public interface CommentService {

    /** Комментарии объявления. */
    Comments getComments(Integer adId);

    /** Добавление комментария к объявлению. */
    Comment addComment(String email, Integer adId, CreateOrUpdateComment createOrUpdateComment);

    /** Обновление комментария (автор или администратор). */
    Comment updateComment(String email, Integer adId, Integer commentId,
                          CreateOrUpdateComment createOrUpdateComment);

    /** Удаление комментария (автор или администратор). */
    void deleteComment(String email, Integer adId, Integer commentId);
}
