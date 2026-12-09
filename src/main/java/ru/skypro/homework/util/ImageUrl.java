package ru.skypro.homework.util;

/**
 * Утилита для формирования ссылок на картинки.
 * <p>
 * В DTO поля {@code image} содержат не имя файла, а часть URL, по которому фронтенд
 * может получить байты картинки. Путь начинается с «корня», потому что фронтенд
 * конкатенирует его с адресом сервера ({@code http://localhost:8080}).
 */
public final class ImageUrl {

    private static final String ADS_IMAGE_PREFIX = "/ads/image/";
    private static final String USERS_IMAGE_PREFIX = "/users/image/";

    private ImageUrl() {
    }

    /** Ссылка на картинку объявления по id объявления. */
    public static String forAd(Integer adId) {
        return ADS_IMAGE_PREFIX + adId;
    }

    /** Ссылка на аватар пользователя по id пользователя. */
    public static String forUser(Integer userId) {
        return USERS_IMAGE_PREFIX + userId;
    }
}
