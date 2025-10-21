package ru.test.project.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.test.project.dto.CommentCreateDto;
import ru.test.project.dto.CommentDto;
import ru.test.project.dto.CommentUpdateDto;
import ru.test.project.entity.CommentEntity;
import ru.test.project.entity.PostEntity;
import ru.test.project.exception.RecordNotFoundException;
import ru.test.project.mapper.CommentMapper;
import ru.test.project.repository.CommentRepository;
import ru.test.project.service.CommentService;
import ru.test.project.service.PostService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final PostService postService;
    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;

    @Override
    public List<CommentDto> getPostComments(Long postId) {
        checkIfPostExists(postId);
        return commentRepository.getPostComments(postId).stream()
                .map(commentMapper::toDto)
                .toList();
    }

    @Override
    public CommentDto getPostCommentById(Long postId, Long commentId) {
        checkIfPostExists(postId);
        return commentMapper.toDto(getEntityById(commentId));
    }

    @Override
    public CommentDto addCommentToPost(Long postId, CommentCreateDto comment) {
        checkIfPostExists(postId);
        CommentEntity commentEntity = commentMapper.toCommentEntity(comment);
        commentEntity.setPostId(postId);
        return commentMapper.toDto(commentRepository.addCommentToPost(postId, commentEntity));
    }

    @Override
    public CommentDto updateComment(Long postId, Long commentId, CommentUpdateDto updateDto) {
        checkIfPostExists(postId);
        checkIfCommentExists(commentId);
        CommentEntity commentEntity = CommentEntity.builder()
                .id(updateDto.getId())
                .postId(updateDto.getPostId())
                .text(updateDto.getText())
                .build();
        commentRepository.update(commentEntity);
        return commentMapper.toDto(commentEntity);
    }

    @Override
    public CommentEntity getEntityById(Long id) {
        Optional<CommentEntity> commentEntity = commentRepository.getCommentById(id);
        if (commentEntity.isPresent()) {
            return commentEntity.get();
        } else {
            throw new RecordNotFoundException(CommentEntity.class, "id", id);
        }
    }

    @Override
    public void deleteComment(Long postId, Long commentId) {
        checkIfPostExists(postId);
        commentRepository.deleteById(commentId);
    }

    private void checkIfCommentExists(Long commentId) {
        if (!commentRepository.existsById(commentId)) {
            throw new RecordNotFoundException(CommentEntity.class, "id", commentId);
        }
    }

    private void checkIfPostExists(Long postId) {
        if (!postService.existsById(postId)) {
            throw new RecordNotFoundException(PostEntity.class, "id", postId);
        }
    }
}
