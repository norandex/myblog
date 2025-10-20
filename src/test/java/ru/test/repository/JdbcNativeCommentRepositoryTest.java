package ru.test.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import ru.test.project.configuration.DataSourceConfiguration;
import ru.test.project.entity.CommentEntity;
import ru.test.project.repository.CommentRepository;
import ru.test.project.repository.impl.JdbcNativeCommentRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(classes = {DataSourceConfiguration.class, JdbcNativeCommentRepository.class})
@TestPropertySource(locations = "classpath:test-application.properties")
public class JdbcNativeCommentRepositoryTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private CommentRepository commentRepository;

    @BeforeEach
    void setUp() {

        jdbcTemplate.execute("DELETE FROM post_tags");
        jdbcTemplate.execute("DELETE FROM tags");
        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM posts");
        jdbcTemplate.execute("""
                    INSERT INTO posts (id, title, likes_count, text)
                    VALUES (1, 'random title 1', 10, 'some text')
                """);
        jdbcTemplate.execute("""
                    INSERT INTO posts (id, title, likes_count, text)
                    VALUES (2, 'random title 2', 50, 'example text')
                """);
        jdbcTemplate.execute("""
                    INSERT INTO posts (id, title, likes_count, text)
                    VALUES (3, 'another theme', 0, 'really nice text')
                """);
        jdbcTemplate.execute("""
                    INSERT INTO posts (id, title, likes_count, text)
                    VALUES (4, 'sad title', 1, 'sad text')
                """);
        jdbcTemplate.execute("""
                    INSERT INTO tags (id, name)
                    VALUES (1, 'nice_tag')
                """);
        jdbcTemplate.execute("""
                    INSERT INTO tags (id, name)
                    VALUES (2, 'bad_tag')
                """);
        jdbcTemplate.execute("""
                    INSERT INTO tags (id, name)
                    VALUES (3, 'another_tag')
                """);
        jdbcTemplate.execute("""
                    INSERT INTO COMMENTS (post_id, text)
                    VALUES (1, 'nice comment')
                """);
        jdbcTemplate.execute("""
                    INSERT INTO COMMENTS (post_id, text)
                    VALUES (1, 'not nice comment')
                """);
        jdbcTemplate.execute("""
                    INSERT INTO COMMENTS (post_id, text)
                    VALUES (2, 'another comment')
                """);
        jdbcTemplate.execute("""
                    INSERT INTO COMMENTS (post_id, text)
                    VALUES (3, 'bad comment')
                """);
        jdbcTemplate.execute("""
                    INSERT INTO post_tags (post_id, tag_id)
                    VALUES (1, 1)
                """);
        jdbcTemplate.execute("""
                    INSERT INTO post_tags (post_id, tag_id)
                    VALUES (1, 2)
                """);
        jdbcTemplate.execute("""
                    INSERT INTO post_tags (post_id, tag_id)
                    VALUES (2, 1)
                """);
        jdbcTemplate.execute("""
                    INSERT INTO post_tags (post_id, tag_id)
                    VALUES (3, 1)
                """);
    }

    @Test
    void getCommentById_shouldReturnComment() {
        Long desiredId = 1L;
        CommentEntity comment = commentRepository.getCommentById(desiredId).orElse(null);
        assertNotNull(comment);

        assertEquals(comment.getText(), "nice comment");
        assertEquals(comment.getId(), desiredId);
    }

    @Test
    void getPostComments_shouldReturnPostComments() {
        Long postId = 1L;
        List<CommentEntity> comments = commentRepository.getPostComments(postId);
        assertEquals(2, comments.size());
        assertEquals(comments.get(0).getPostId(), postId);
        assertEquals(comments.get(1).getPostId(), postId);
    }

    @Test
    void addCommentToPost_shouldAddCommentToPost() {
        Long postId = 4L;
        CommentEntity comment = new CommentEntity();
        comment.setPostId(postId);
        comment.setText("new comment");
        commentRepository.addCommentToPost(postId, comment);
        List<CommentEntity> comments = commentRepository.getPostComments(postId);
        assertEquals(1, comments.size());
        assertEquals(comments.getFirst().getPostId(), postId);
        assertEquals(comments.getFirst().getText(), "new comment");
    }

    @Test
    void existsById_shouldReturnTrueIfCommentExists() {
        Long postId = 2L;
        List<CommentEntity> comments = commentRepository.getPostComments(postId);
        Long commentId = comments.getFirst().getId();
        assertTrue(commentRepository.existsById(commentId));
        assertFalse(commentRepository.existsById(100L));
    }

    @Test
    void deleteById_shouldDeleteComment() {
        Long postId = 2L;
        List<CommentEntity> comments = commentRepository.getPostComments(postId);
        Long commentId = comments.getFirst().getId();
        commentRepository.deleteById(commentId);
        assertFalse(commentRepository.existsById(commentId));
    }

    @Test
    void updateComment_shouldUpdateComment() {
        Long postId = 2L;
        List<CommentEntity> comments = commentRepository.getPostComments(postId);
        CommentEntity comment = comments.getFirst();
        comment.setText("updated text");
        commentRepository.update(comment);
        CommentEntity updatedComment = commentRepository.getCommentById(comment.getId()).orElse(null);
        assertNotNull(updatedComment);
        assertEquals("updated text", updatedComment.getText());
    }
}
