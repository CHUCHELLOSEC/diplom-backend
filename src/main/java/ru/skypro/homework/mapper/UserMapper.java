package ru.skypro.homework.mapper;

import org.mapstruct.AfterMapping;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import ru.skypro.homework.dto.Register;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.util.ImageUrl;

/**
 * Маппер пользователя: Entity &lt;-&gt; DTO.
 * Реализацию генерирует MapStruct во время компиляции.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    /** Entity -> DTO. Пароль в API не отдаётся, ссылка на аватар собирается в {@link #fillImage}. */
    @Mapping(target = "image", ignore = true)
    User toDto(UserEntity entity);

    /**
     * DTO регистрации -> Entity. Пароль хешируется в сервисе, поэтому здесь игнорируется.
     * Поле {@code username} в API соответствует полю {@code email} в БД.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "email", source = "username")
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "image", ignore = true)
    UserEntity toEntity(Register register);

    /** Обновление Entity значениями из DTO: поля, пришедшие как {@code null}, не меняются. */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "image", ignore = true)
    void updateEntity(UpdateUser dto, @MappingTarget UserEntity entity);

    /** Подставляет ссылку на аватар, если он загружен. */
    @AfterMapping
    default void fillImage(UserEntity entity, @MappingTarget User dto) {
        if (entity.getImage() != null) {
            dto.setImage(ImageUrl.forUser(entity.getId()));
        }
    }
}
