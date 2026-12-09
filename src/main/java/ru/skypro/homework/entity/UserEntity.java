package ru.skypro.homework.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Сущность пользователя (таблица {@code users}).
 * В колонке {@code password} хранится BCrypt-хеш пароля, а не сам пароль.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Логин пользователя (в API он называется {@code username}/{@code email}). */
    @Column(name = "email", nullable = false, unique = true, length = 32)
    private String email;

    /** BCrypt-хеш пароля. */
    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "first_name", nullable = false, length = 16)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 16)
    private String lastName;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 10)
    private Role role;

    /**
     * Имя файла с аватаром в папке картинок. {@code null} — аватар не загружен.
     * Сам файл лежит в файловой системе, в БД хранится только имя (этап IV ТЗ).
     */
    @Column(name = "image", length = 255)
    private String image;
}
