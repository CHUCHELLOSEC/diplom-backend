package ru.skypro.homework.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.skypro.homework.entity.AdEntity;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с объявлениями.
 */
public interface AdRepository extends JpaRepository<AdEntity, Integer> {

    /** Все объявления. Автор подгружается сразу, чтобы избежать N+1 при маппинге в DTO. */
    @Override
    @EntityGraph(attributePaths = "author")
    List<AdEntity> findAll();

    /** Объявление по id вместе с автором. */
    @Override
    @EntityGraph(attributePaths = "author")
    Optional<AdEntity> findById(Integer id);

    /** Объявления конкретного пользователя (по его логину). */
    @EntityGraph(attributePaths = "author")
    List<AdEntity> findAllByAuthorEmailOrderByIdDesc(String email);
}
