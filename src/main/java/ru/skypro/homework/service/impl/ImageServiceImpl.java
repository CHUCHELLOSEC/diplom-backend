package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.BadRequestException;
import ru.skypro.homework.exception.NotFoundException;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.security.AccessService;
import ru.skypro.homework.service.ImageService;
import ru.skypro.homework.storage.ImageData;
import ru.skypro.homework.storage.ImageStorage;

import java.util.Locale;

/**
 * Реализация работы с картинками.
 * В БД хранится только имя файла, сами файлы лежат в файловой системе.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImageServiceImpl implements ImageService {

    private static final String IMAGE_CONTENT_TYPE_PREFIX = "image/";

    private final UserRepository userRepository;
    private final AdRepository adRepository;
    private final ImageStorage imageStorage;
    private final AccessService accessService;

    @Override
    @Transactional
    public void updateUserImage(String email, MultipartFile image) {
        UserEntity user = accessService.requireUser(email);

        String newFilename = storeImage(image);
        String oldFilename = user.getImage();
        user.setImage(newFilename);
        userRepository.save(user);
        deleteIfPresent(oldFilename);

        log.info("Пользователь {} обновил аватар", email);
    }

    @Override
    @Transactional
    public void updateAdImage(String email, Integer adId, MultipartFile image) {
        AdEntity ad = adRepository.findById(adId)
                .orElseThrow(() -> new NotFoundException("Объявление с id " + adId + " не найдено"));
        UserEntity currentUser = accessService.requireUser(email);
        accessService.checkCanModify(currentUser, ad.getAuthor());

        String newFilename = storeImage(image);
        String oldFilename = ad.getImage();
        ad.setImage(newFilename);
        adRepository.save(ad);
        deleteIfPresent(oldFilename);

        log.info("Пользователь {} обновил картинку объявления {}", email, adId);
    }

    @Override
    @Transactional(readOnly = true)
    public ImageData getUserImage(Integer userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id " + userId + " не найден"));
        if (user.getImage() == null) {
            throw new NotFoundException("Аватар пользователя не загружен");
        }
        return readImage(user.getImage());
    }

    @Override
    @Transactional(readOnly = true)
    public ImageData getAdImage(Integer adId) {
        AdEntity ad = adRepository.findById(adId)
                .orElseThrow(() -> new NotFoundException("Объявление с id " + adId + " не найдено"));
        if (ad.getImage() == null) {
            throw new NotFoundException("Картинка объявления не загружена");
        }
        return readImage(ad.getImage());
    }

    @Override
    public String storeImage(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new BadRequestException("Файл изображения не передан");
        }
        String contentType = image.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith(IMAGE_CONTENT_TYPE_PREFIX)) {
            throw new BadRequestException("Файл должен быть изображением");
        }
        return imageStorage.store(image);
    }

    @Override
    public void deleteImage(String filename) {
        deleteIfPresent(filename);
    }

    private void deleteIfPresent(String filename) {
        if (filename != null) {
            imageStorage.delete(filename);
        }
    }

    private ImageData readImage(String filename) {
        return imageStorage.load(filename)
                .map(bytes -> new ImageData(bytes, filename))
                .orElseThrow(() -> new NotFoundException("Файл картинки не найден"));
    }
}
