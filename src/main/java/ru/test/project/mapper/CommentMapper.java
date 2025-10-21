package ru.test.project.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.test.project.dto.CommentCreateDto;
import ru.test.project.dto.CommentDto;
import ru.test.project.entity.CommentEntity;

@Mapper(componentModel = "spring")
public interface CommentMapper {

    CommentDto toDto(CommentEntity commentEntity);

    @Mapping(target = "postEntity", ignore = true)
    @Mapping(target = "postId", ignore = true)
    CommentEntity toCommentEntity(CommentCreateDto comment);
}
