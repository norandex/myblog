package ru.test.project.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import ru.test.project.dto.PostCreateDto;
import ru.test.project.dto.PostShortDto;
import ru.test.project.entity.CommentEntity;
import ru.test.project.entity.PostEntity;
import ru.test.project.entity.TagEntity;

import java.util.ArrayList;
import java.util.List;

@Mapper(componentModel = "spring")
public interface PostMapper {

    @Mapping(source = "tags", target = "tags", qualifiedByName = "mapTagsToString")
    @Mapping(source = "comments", target = "commentsCount", qualifiedByName = "mapCommentsToCount")
    PostShortDto toShortDto(PostEntity postEntity);

    @Mapping(ignore = true, target = "tags")
    PostEntity toPostEntity(PostCreateDto post);


    @Named("mapTagsToString")
    default List<String> mapTagsToString(List<TagEntity> tags) {
        if (tags == null) {
            return new ArrayList<>();
        }
        return tags.stream()
                .map(TagEntity::getName)
                .toList();
    }

    @Named("mapCommentsToCount")
    default Long countComments(List<CommentEntity> comments) {
        return comments != null ? comments.size() : 0L;
    }
}
