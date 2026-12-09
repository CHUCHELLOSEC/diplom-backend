package ru.skypro.homework.mapper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.entity.CommentEntity;
import ru.skypro.homework.entity.UserEntity;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit-тесты маппера комментариев.
 */
class CommentMapperTest {

    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2024, 1, 1, 10, 0);

    private final CommentMapper mapper = Mappers.getMapper(CommentMapper.class);

    @Test
    @DisplayName("Entity -> Comment: id становится pk, дата — в миллисекундах")
    void mapsEntityToCommentDto() {
        CommentEntity entity = commentEntity();
        entity.setId(2);

        Comment dto = mapper.toDto(entity);

        assertThat(dto.getPk()).isEqualTo(2);
        assertThat(dto.getAuthor()).isEqualTo(10);
        assertThat(dto.getAuthorFirstName()).isEqualTo("Ivan");
        assertThat(dto.getText()).isEqualTo("Nice bike, I like it");
        assertThat(dto.getCreatedAt()).isEqualTo(expectedMillis());
        assertThat(dto.getAuthorImage()).isNull();
    }

    @Test
    @DisplayName("Entity -> Comment: ссылка на аватар автора, если она загружена")
    void mapsAuthorAvatar() {
        CommentEntity entity = commentEntity();
        entity.setId(2);
        entity.getAuthor().setImage("avatar.png");

        Comment dto = mapper.toDto(entity);

        assertThat(dto.getAuthorImage()).isEqualTo("/users/image/10");
    }

    @Test
    @DisplayName("Список Entity -> обёртка Comments с количеством")
    void mapsListToCommentsWrapper() {
        Comments comments = mapper.toCommentsDto(List.of(commentEntity(), commentEntity()));

        assertThat(comments.getCount()).isEqualTo(2);
        assertThat(comments.getResults()).hasSize(2);
    }

    private long expectedMillis() {
        return CREATED_AT.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    private CommentEntity commentEntity() {
        UserEntity author = new UserEntity();
        author.setId(10);
        author.setFirstName("Ivan");
        author.setLastName("Petrov");

        CommentEntity entity = new CommentEntity();
        entity.setAuthor(author);
        entity.setText("Nice bike, I like it");
        entity.setCreatedAt(CREATED_AT);
        return entity;
    }
}
