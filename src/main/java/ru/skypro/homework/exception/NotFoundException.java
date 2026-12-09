package ru.skypro.homework.exception;

/**
 * Запрашиваемый объект не найден. Преобразуется в HTTP 404.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
