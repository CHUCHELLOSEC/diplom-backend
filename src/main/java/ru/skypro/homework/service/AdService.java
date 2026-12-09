package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;

/**
 * Работа с объявлениями.
 */
public interface AdService {

    /** Все объявления платформы. */
    Ads getAllAds();

    /** Объявления текущего пользователя. */
    Ads getMyAds(String email);

    /** Создание объявления с картинкой. */
    Ad addAd(String email, CreateOrUpdateAd properties, MultipartFile image);

    /** Подробная информация об объявлении. */
    ExtendedAd getAd(Integer id);

    /** Обновление объявления (владелец или администратор). */
    Ad updateAd(String email, Integer id, CreateOrUpdateAd properties);

    /** Удаление объявления (владелец или администратор). */
    void deleteAd(String email, Integer id);
}
