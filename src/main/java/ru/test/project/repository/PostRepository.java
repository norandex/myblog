package ru.test.project.repository;

import ru.test.project.entity.PostEntity;
import ru.test.project.model.SearchCriteria;

import java.util.List;
import java.util.Optional;

public interface PostRepository {

    List<PostEntity> findAllWithTagsAndComments(SearchCriteria searchCriteria, Integer pageSize, Integer pageNumber);

    List<PostEntity> findAll(SearchCriteria searchCriteria, Integer pageSize, Integer pageNumber);

    List<PostEntity> getAll();

    PostEntity update(PostEntity post);

    void delete(PostEntity post);

    PostEntity create(PostEntity post);

    Integer countPosts(SearchCriteria search);

    PostEntity incrementLikes(PostEntity postEntity);

    Optional<PostEntity> getById(Long id);

    PostEntity updateImage(PostEntity postEntity);

    Boolean existsById(Long id);
}
