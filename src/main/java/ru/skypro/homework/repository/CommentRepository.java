package ru.skypro.homework.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.skypro.homework.entity.CommentEntity;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с комментариями.
 */
public interface CommentRepository extends JpaRepository<CommentEntity, Integer> {

    /** Комментарии объявления в порядке создания. */
    @EntityGraph(attributePaths = {"author", "ad"})
    List<CommentEntity> findAllByAdIdOrderByCreatedAtAsc(Integer adId);

    /** Комментарий по id вместе с автором и объявлением (нужно для проверки прав). */
    @Override
    @EntityGraph(attributePaths = {"author", "ad"})
    Optional<CommentEntity> findById(Integer id);

    /** Удаление комментариев при удалении объявления. */
    void deleteAllByAdId(Integer adId);
}
