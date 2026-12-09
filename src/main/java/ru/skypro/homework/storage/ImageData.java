package ru.skypro.homework.storage;

/**
 * Содержимое картинки вместе с именем файла (нужно, чтобы определить MIME-тип при отдаче).
 */
public record ImageData(byte[] bytes, String filename) {
}
