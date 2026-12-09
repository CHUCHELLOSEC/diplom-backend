package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.NotFoundException;
import ru.skypro.homework.mapper.AdMapper;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.CommentRepository;
import ru.skypro.homework.security.AccessService;
import ru.skypro.homework.service.AdService;
import ru.skypro.homework.service.ImageService;

/**
 * Реализация работы с объявлениями.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdServiceImpl implements AdService {

    private final AdRepository adRepository;
    private final CommentRepository commentRepository;
    private final AdMapper adMapper;
    private final AccessService accessService;
    private final ImageService imageService;

    @Override
    @Transactional(readOnly = true)
    public Ads getAllAds() {
        return adMapper.toAdsDto(adRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Ads getMyAds(String email) {
        return adMapper.toAdsDto(adRepository.findAllByAuthorEmailOrderByIdDesc(email));
    }

    @Override
    @Transactional
    public Ad addAd(String email, CreateOrUpdateAd properties, MultipartFile image) {
        UserEntity author = accessService.requireUser(email);

        AdEntity ad = new AdEntity();
        ad.setAuthor(author);
        ad.setTitle(properties.getTitle());
        ad.setPrice(properties.getPrice());
        ad.setDescription(properties.getDescription());
        ad.setImage(imageService.storeImage(image));
        adRepository.save(ad);

        log.info("Пользователь {} создал объявление {}", email, ad.getId());
        return adMapper.toDto(ad);
    }

    @Override
    @Transactional(readOnly = true)
    public ExtendedAd getAd(Integer id) {
        return adMapper.toExtendedDto(findAd(id));
    }

    @Override
    @Transactional
    public Ad updateAd(String email, Integer id, CreateOrUpdateAd properties) {
        AdEntity ad = findAd(id);
        UserEntity currentUser = accessService.requireUser(email);
        accessService.checkCanModify(currentUser, ad.getAuthor());

        ad.setTitle(properties.getTitle());
        ad.setPrice(properties.getPrice());
        ad.setDescription(properties.getDescription());
        adRepository.save(ad);

        log.info("Пользователь {} обновил объявление {}", email, id);
        return adMapper.toDto(ad);
    }

    @Override
    @Transactional
    public void deleteAd(String email, Integer id) {
        AdEntity ad = findAd(id);
        UserEntity currentUser = accessService.requireUser(email);
        accessService.checkCanModify(currentUser, ad.getAuthor());

        String imageFilename = ad.getImage();
        commentRepository.deleteAllByAdId(id);
        adRepository.delete(ad);
        if (imageFilename != null) {
            imageService.deleteImage(imageFilename);
        }

        log.info("Пользователь {} удалил объявление {}", email, id);
    }

    private AdEntity findAd(Integer id) {
        return adRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Объявление с id " + id + " не найдено"));
    }
}
