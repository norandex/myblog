package ru.test.project.repository;

import ru.test.project.entity.CommentEntity;

import java.util.List;
import java.util.Optional;

public interface CommentRepository {

    List<CommentEntity> getPostComments(Long postId);

    Optional<CommentEntity> getCommentById(Long commentId);

    CommentEntity addCommentToPost(Long postId, CommentEntity comment);

    void deleteById(Long commentId);

    Boolean existsById(Long commentId);

    CommentEntity update(CommentEntity commentEntity);


}
