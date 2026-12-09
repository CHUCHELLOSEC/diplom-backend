package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.UnauthorizedException;
import ru.skypro.homework.mapper.UserMapper;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.security.AccessService;
import ru.skypro.homework.service.UserService;

/**
 * Реализация работы с профилем пользователя.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final AccessService accessService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public User getCurrentUser(String email) {
        return userMapper.toDto(accessService.requireUser(email));
    }

    @Override
    @Transactional
    public UpdateUser updateCurrentUser(String email, UpdateUser updateUser) {
        UserEntity user = accessService.requireUser(email);
        userMapper.updateEntity(updateUser, user);
        userRepository.save(user);
        log.info("Пользователь {} обновил профиль", email);
        return updateUser;
    }

    @Override
    @Transactional
    public void setPassword(String email, NewPassword newPassword) {
        UserEntity user = accessService.requireUser(email);
        if (!passwordEncoder.matches(newPassword.getCurrentPassword(), user.getPassword())) {
            throw new UnauthorizedException("Текущий пароль указан неверно");
        }
        user.setPassword(passwordEncoder.encode(newPassword.getNewPassword()));
        userRepository.save(user);
        log.info("Пользователь {} изменил пароль", email);
    }
}
