package ru.skypro.homework.exception;

/**
 * Некорректный запрос (валидация, неверный пароль и т.п.). Преобразуется в HTTP 400.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
