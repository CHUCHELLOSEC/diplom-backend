package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.storage.ImageData;

/**
 * Получение и обновление картинок объявлений и аватарок пользователей.
 */
public interface ImageService {

    /** Обновляет аватар текущего пользователя. */
    void updateUserImage(String email, MultipartFile image);

    /** Обновляет картинку объявления (владелец или администратор). */
    void updateAdImage(String email, Integer adId, MultipartFile image);

    /** Возвращает аватар пользователя. */
    ImageData getUserImage(Integer userId);

    /** Возвращает картинку объявления. */
    ImageData getAdImage(Integer adId);

    /**
     * Проверяет и сохраняет картинку, возвращает имя файла.
     * Используется сервисами объявлений и пользователей при создании сущностей.
     */
    String storeImage(MultipartFile image);

    /** Удаляет файл картинки (например, при удалении объявления). */
    void deleteImage(String filename);
}
