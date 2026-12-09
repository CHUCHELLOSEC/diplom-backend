package ru.skypro.homework.mapper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.UserEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit-тесты маппера объявлений.
 */
class AdMapperTest {

    private final AdMapper mapper = Mappers.getMapper(AdMapper.class);

    @Test
    @DisplayName("Entity -> Ad: id становится pk, author — id автора, image — ссылка")
    void mapsEntityToAdDto() {
        AdEntity entity = adEntity();
        entity.setId(3);
        entity.setImage("ad.png");

        Ad dto = mapper.toDto(entity);

        assertThat(dto.getPk()).isEqualTo(3);
        assertThat(dto.getAuthor()).isEqualTo(10);
        assertThat(dto.getTitle()).isEqualTo("Bike");
        assertThat(dto.getPrice()).isEqualTo(1500);
        assertThat(dto.getImage()).isEqualTo("/ads/image/3");
    }

    @Test
    @DisplayName("Entity -> Ad: без картинки ссылка null")
    void mapsEntityWithoutImageToAdDto() {
        AdEntity entity = adEntity();
        entity.setId(3);

        Ad dto = mapper.toDto(entity);

        assertThat(dto.getImage()).isNull();
    }

    @Test
    @DisplayName("Entity -> ExtendedAd: данные автора и картинка")
    void mapsEntityToExtendedAdDto() {
        AdEntity entity = adEntity();
        entity.setId(4);
        entity.setImage("ad.png");

        ExtendedAd dto = mapper.toExtendedDto(entity);

        assertThat(dto.getPk()).isEqualTo(4);
        assertThat(dto.getTitle()).isEqualTo("Bike");
        assertThat(dto.getPrice()).isEqualTo(1500);
        assertThat(dto.getDescription()).isEqualTo("Almost new bike");
        assertThat(dto.getEmail()).isEqualTo("user@mail.ru");
        assertThat(dto.getPhone()).isEqualTo("+7 900 123-45-67");
        assertThat(dto.getAuthorFirstName()).isEqualTo("Ivan");
        assertThat(dto.getAuthorLastName()).isEqualTo("Petrov");
        assertThat(dto.getImage()).isEqualTo("/ads/image/4");
    }

    @Test
    @DisplayName("Список Entity -> обёртка Ads с количеством")
    void mapsListToAdsWrapper() {
        AdEntity first = adEntity();
        first.setId(1);
        AdEntity second = adEntity();
        second.setId(2);

        Ads ads = mapper.toAdsDto(List.of(first, second));

        assertThat(ads.getCount()).isEqualTo(2);
        assertThat(ads.getResults()).hasSize(2);
        assertThat(ads.getResults().get(0).getPk()).isEqualTo(1);
    }

    private AdEntity adEntity() {
        UserEntity author = new UserEntity();
        author.setId(10);
        author.setEmail("user@mail.ru");
        author.setFirstName("Ivan");
        author.setLastName("Petrov");
        author.setPhone("+7 900 123-45-67");

        AdEntity entity = new AdEntity();
        entity.setAuthor(author);
        entity.setTitle("Bike");
        entity.setPrice(1500);
        entity.setDescription("Almost new bike");
        return entity;
    }
}
