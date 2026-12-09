package ru.skypro.homework.service;

import ru.skypro.homework.dto.Login;
import ru.skypro.homework.dto.Register;

/**
 * Авторизация и регистрация пользователей.
 */
public interface AuthService {

    /**
     * Проверяет логин и пароль.
     *
     * @return {@code true}, если учётные данные верны
     */
    boolean login(Login login);

    /**
     * Регистрирует нового пользователя.
     *
     * @throws ru.skypro.homework.exception.BadRequestException если логин уже занят
     */
    void register(Register register);
}
