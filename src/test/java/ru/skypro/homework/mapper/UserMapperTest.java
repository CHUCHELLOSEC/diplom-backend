package ru.skypro.homework.mapper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import ru.skypro.homework.dto.Register;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.entity.Role;
import ru.skypro.homework.entity.UserEntity;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit-тесты маппера пользователя.
 */
class UserMapperTest {

    private final UserMapper mapper = Mappers.getMapper(UserMapper.class);

    @Test
    @DisplayName("Entity -> DTO: все поля и ссылка на аватар")
    void mapsEntityToDto() {
        UserEntity entity = userEntity();
        entity.setId(5);
        entity.setImage("avatar.png");

        User dto = mapper.toDto(entity);

        assertThat(dto.getId()).isEqualTo(5);
        assertThat(dto.getEmail()).isEqualTo("user@mail.ru");
        assertThat(dto.getFirstName()).isEqualTo("Ivan");
        assertThat(dto.getLastName()).isEqualTo("Petrov");
        assertThat(dto.getPhone()).isEqualTo("+7 900 123-45-67");
        assertThat(dto.getRole()).isEqualTo(Role.ADMIN);
        assertThat(dto.getImage()).isEqualTo("/users/image/5");
    }

    @Test
    @DisplayName("Entity -> DTO: без аватара ссылка null")
    void mapsEntityWithoutAvatarToDto() {
        UserEntity entity = userEntity();
        entity.setId(7);

        User dto = mapper.toDto(entity);

        assertThat(dto.getImage()).isNull();
    }

    @Test
    @DisplayName("Register -> Entity: username становится email, пароль не маппится")
    void mapsRegisterToEntity() {
        Register register = new Register();
        register.setUsername("new@mail.ru");
        register.setPassword("password123");
        register.setFirstName("Petr");
        register.setLastName("Sidorov");
        register.setPhone("+7 900 111-22-33");
        register.setRole(Role.USER);

        UserEntity entity = mapper.toEntity(register);

        assertThat(entity.getId()).isNull();
        assertThat(entity.getEmail()).isEqualTo("new@mail.ru");
        assertThat(entity.getPassword()).isNull();
        assertThat(entity.getFirstName()).isEqualTo("Petr");
        assertThat(entity.getLastName()).isEqualTo("Sidorov");
        assertThat(entity.getPhone()).isEqualTo("+7 900 111-22-33");
        assertThat(entity.getRole()).isEqualTo(Role.USER);
        assertThat(entity.getImage()).isNull();
    }

    @Test
    @DisplayName("UpdateUser -> Entity: null-поля не затирают существующие значения")
    void updatesOnlyNotNullFields() {
        UserEntity entity = userEntity();
        UpdateUser update = new UpdateUser();
        update.setLastName("Sidorov");

        mapper.updateEntity(update, entity);

        assertThat(entity.getFirstName()).isEqualTo("Ivan");
        assertThat(entity.getLastName()).isEqualTo("Sidorov");
        assertThat(entity.getPhone()).isEqualTo("+7 900 123-45-67");
        assertThat(entity.getEmail()).isEqualTo("user@mail.ru");
    }

    private UserEntity userEntity() {
        UserEntity entity = new UserEntity();
        entity.setEmail("user@mail.ru");
        entity.setPassword("hash");
        entity.setFirstName("Ivan");
        entity.setLastName("Petrov");
        entity.setPhone("+7 900 123-45-67");
        entity.setRole(Role.ADMIN);
        return entity;
    }
}
