package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skypro.homework.dto.Login;
import ru.skypro.homework.dto.Register;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.BadRequestException;
import ru.skypro.homework.mapper.UserMapper;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.AuthService;

/**
 * Реализация авторизации и регистрации.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public boolean login(Login login) {
        return userRepository.findByEmail(login.getUsername())
                .map(user -> passwordEncoder.matches(login.getPassword(), user.getPassword()))
                .orElse(false);
    }

    @Override
    @Transactional
    public void register(Register register) {
        if (userRepository.existsByEmail(register.getUsername())) {
            throw new BadRequestException("Пользователь с логином " + register.getUsername() + " уже существует");
        }

        UserEntity user = userMapper.toEntity(register);
        user.setPassword(passwordEncoder.encode(register.getPassword()));
        userRepository.save(user);
        log.info("Зарегистрирован новый пользователь с ролью {}", register.getRole());
    }
}
