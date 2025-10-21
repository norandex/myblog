package ru.test.project.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ru.test.project.dto.CommentCreateDto;
import ru.test.project.dto.CommentDto;
import ru.test.project.dto.CommentUpdateDto;
import ru.test.project.service.CommentService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts")
@Slf4j
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/{postId}/comments")
    public List<CommentDto> getById(@PathVariable(name = "postId") Long postId) {
        return commentService.getPostComments(postId);
    }

    @GetMapping("/{postId}/comments/{commentId}")
    public CommentDto getById(@PathVariable(name = "postId") Long postId,
                              @PathVariable(name = "commentId") Long commentId) {
        return commentService.getPostCommentById(postId, commentId);
    }

    @PostMapping("/{postId}/comments")
    public CommentDto addComment(@PathVariable(name = "postId") Long postId,
                                 @RequestBody @Valid CommentCreateDto comment) {
        return commentService.addCommentToPost(postId, comment);
    }

    @PutMapping("/{postId}/comments/{commentId}")
    public CommentDto editComment(@PathVariable(name = "postId") Long postId,
                                  @PathVariable(name = "commentId") Long commentId,
                                  @RequestBody @Valid CommentUpdateDto comment) {
        return commentService.updateComment(postId, commentId, comment);
    }

    @DeleteMapping("/{postId}/comments/{commentId}")
    public void deleteComment(@PathVariable(name = "postId") Long postId,
                              @PathVariable(name = "postId") Long commentId) {
        commentService.deleteComment(postId, commentId);
    }

}
