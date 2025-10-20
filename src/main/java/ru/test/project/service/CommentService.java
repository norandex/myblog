package ru.test.project.service;

import ru.test.project.dto.CommentCreateDto;
import ru.test.project.dto.CommentDto;
import ru.test.project.dto.CommentUpdateDto;
import ru.test.project.entity.CommentEntity;

import java.util.List;

public interface CommentService {

    List<CommentDto> getPostComments(Long postId);

    CommentDto getPostCommentById(Long postId, Long commentId);

    CommentDto addCommentToPost(Long postId, CommentCreateDto comment);

    CommentEntity getEntityById(Long id);

    CommentDto updateComment(Long postId, Long commentId, CommentUpdateDto comment);

    void deleteComment(Long postId, Long commentId);
}
