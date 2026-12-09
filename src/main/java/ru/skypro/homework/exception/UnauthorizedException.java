package ru.skypro.homework.exception;

/**
 * Пользователь не авторизован или указал неверные учётные данные. Преобразуется в HTTP 401.
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
