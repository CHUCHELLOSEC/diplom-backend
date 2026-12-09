package ru.skypro.homework.service;

import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;

/**
 * Профиль авторизованного пользователя.
 */
public interface UserService {

    /** Информация о текущем пользователе. */
    User getCurrentUser(String email);

    /** Обновление профиля текущего пользователя. */
    UpdateUser updateCurrentUser(String email, UpdateUser updateUser);

    /** Смена пароля текущего пользователя. */
    void setPassword(String email, NewPassword newPassword);
}
