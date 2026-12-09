package ru.skypro.homework.mapper;

import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.util.ImageUrl;

import java.util.List;

/**
 * Маппер объявления: Entity &lt;-&gt; DTO.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AdMapper {

    /** Entity -> краткий DTO для списка объявлений. */
    @Mapping(target = "pk", source = "id")
    @Mapping(target = "author", source = "author.id")
    @Mapping(target = "image", ignore = true)
    Ad toDto(AdEntity entity);

    /** Entity -> подробный DTO страницы объявления. */
    @Mapping(target = "pk", source = "id")
    @Mapping(target = "authorFirstName", source = "author.firstName")
    @Mapping(target = "authorLastName", source = "author.lastName")
    @Mapping(target = "email", source = "author.email")
    @Mapping(target = "phone", source = "author.phone")
    @Mapping(target = "image", ignore = true)
    ExtendedAd toExtendedDto(AdEntity entity);

    /** Список Entity -> список кратких DTO. */
    List<Ad> toDtoList(List<AdEntity> entities);

    /** Список Entity -> обёртка {@link Ads} с количеством. */
    default Ads toAdsDto(List<AdEntity> entities) {
        List<Ad> results = toDtoList(entities);
        return new Ads(results.size(), results);
    }

    @AfterMapping
    default void fillImage(AdEntity entity, @MappingTarget Ad dto) {
        if (entity.getImage() != null) {
            dto.setImage(ImageUrl.forAd(entity.getId()));
        }
    }

    @AfterMapping
    default void fillImage(AdEntity entity, @MappingTarget ExtendedAd dto) {
        if (entity.getImage() != null) {
            dto.setImage(ImageUrl.forAd(entity.getId()));
        }
    }
}
