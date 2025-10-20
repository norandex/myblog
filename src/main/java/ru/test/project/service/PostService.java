package ru.test.project.service;

import ru.test.project.dto.PostCreateDto;
import ru.test.project.dto.PostShortDto;
import ru.test.project.dto.PostUpdateDto;
import ru.test.project.entity.PostEntity;
import ru.test.project.model.SearchCriteria;
import ru.test.project.util.SearchCriteriaParser;

import java.util.List;

public interface PostService {

    List<PostShortDto> getAll(SearchCriteria search, Integer pageSize, Integer pageNumber);

    PostShortDto getById(Long id);

    void deletePost(Long id);

    PostShortDto editPost(Long id, PostUpdateDto updateDto);

    PostShortDto addPost(PostCreateDto post);

    PostShortDto likePost(Long id);

    PostEntity getEntityById(Long postId);

    Boolean existsById(Long id);
}
