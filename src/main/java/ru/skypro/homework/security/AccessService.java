package ru.skypro.homework.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import ru.skypro.homework.entity.Role;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.NotFoundException;
import ru.skypro.homework.repository.UserRepository;

import java.util.Objects;

/**
 * Проверка прав текущего пользователя. Вынесено в отдельный компонент,
 * чтобы не дублировать одну и ту же логику в разных сервисах.
 */
@Component
@RequiredArgsConstructor
public class AccessService {

    private final UserRepository userRepository;

    /**
     * Загружает пользователя по логину (email). Если пользователя нет — 404.
     */
    public UserEntity requireUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Пользователь с логином " + email + " не найден"));
    }

    public boolean isAdmin(UserEntity user) {
        return user.getRole() == Role.ADMIN;
    }

    /**
     * Проверяет, что текущий пользователь может изменять/удалять объект:
     * либо он владелец, либо администратор.
     */
    public void checkCanModify(UserEntity currentUser, UserEntity owner) {
        if (!isAdmin(currentUser) && !Objects.equals(currentUser.getId(), owner.getId())) {
            throw new AccessDeniedException("Недостаточно прав для изменения чужого объекта");
        }
    }
}
