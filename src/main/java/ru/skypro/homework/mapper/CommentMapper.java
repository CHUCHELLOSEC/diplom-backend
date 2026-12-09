package ru.skypro.homework.mapper;

import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.entity.CommentEntity;
import ru.skypro.homework.util.ImageUrl;

import java.time.ZoneId;
import java.util.List;

/**
 * Маппер комментария: Entity &lt;-&gt; DTO.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CommentMapper {

    /** Entity -> DTO. Дата конвертируется в миллисекунды, ссылка на аватар собирается отдельно. */
    @Mapping(target = "pk", source = "id")
    @Mapping(target = "author", source = "author.id")
    @Mapping(target = "authorFirstName", source = "author.firstName")
    @Mapping(target = "authorImage", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Comment toDto(CommentEntity entity);

    /** Список Entity -> список DTO. */
    List<Comment> toDtoList(List<CommentEntity> entities);

    /** Список Entity -> обёртка {@link Comments} с количеством. */
    default Comments toCommentsDto(List<CommentEntity> entities) {
        List<Comment> results = toDtoList(entities);
        return new Comments(results.size(), results);
    }

    @AfterMapping
    default void fillExtraFields(CommentEntity entity, @MappingTarget Comment dto) {
        dto.setCreatedAt(entity.getCreatedAt()
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli());
        if (entity.getAuthor().getImage() != null) {
            dto.setAuthorImage(ImageUrl.forUser(entity.getAuthor().getId()));
        }
    }
}
