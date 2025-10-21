package ru.test.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import ru.test.project.configuration.DataSourceConfiguration;
import ru.test.project.entity.PostEntity;
import ru.test.project.model.SearchCriteria;
import ru.test.project.repository.PostRepository;
import ru.test.project.repository.impl.JdbcNativePostRepository;
import ru.test.project.util.SearchCriteriaParser;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(classes = {DataSourceConfiguration.class, JdbcNativePostRepository.class})
@TestPropertySource(locations = "classpath:test-application.properties")
public class JdbcNativePostRepositoryTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PostRepository postRepository;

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
        jdbcTemplate.execute("ALTER TABLE posts ALTER COLUMN id RESTART WITH 5");
        jdbcTemplate.execute("ALTER TABLE tags ALTER COLUMN id RESTART WITH 4");
        jdbcTemplate.execute("ALTER TABLE comments ALTER COLUMN id RESTART WITH 5");
    }

    @Test
    void save_shouldAddPostToDatabase() {
        PostEntity post = new PostEntity(5L, "Post title", "some text", 25L, "path");

        postRepository.create(post);

        List<PostEntity> allPosts = postRepository.getAll();
        PostEntity savedPost = allPosts.stream()
                .filter(u -> u.getId().equals(5L)).findFirst().orElse(null);

        assertNotNull(savedPost);
        assertEquals("Post title", savedPost.getTitle());
        assertEquals("some text", savedPost.getText());
        assertEquals(25L, savedPost.getLikesCount());
        assertEquals("path", savedPost.getImagePath());
    }

    @Test
    void getById_shouldGetPostById() {
        PostEntity post = new PostEntity(5L, "Post title", "some text", 25L, "path");
        postRepository.create(post);

        PostEntity obtainedPost = postRepository.getById(5L).orElse(null);
        assertNotNull(obtainedPost);
        assertEquals(post.getTitle(), obtainedPost.getTitle());
        assertEquals(post.getText(), obtainedPost.getText());
        assertEquals(post.getLikesCount(), obtainedPost.getLikesCount());
        assertEquals(post.getImagePath(), obtainedPost.getImagePath());
    }

    @Test
    void countPosts_shouldReturnNumberOfPosts() {
        String search = "";
        SearchCriteria criteria = SearchCriteriaParser.parse(search);
        Integer amount = postRepository.countPosts(criteria);

        assertNotNull(amount);
        assertEquals(amount, 4);
    }

    @Test
    void updatePost_shouldUpdatePost() {
        Long postId = 1L;
        PostEntity post = postRepository.getById(postId).orElse(null);
        assertNotNull(post);

        post.setTitle("new title");
        postRepository.update(post);

        PostEntity postObtained = postRepository.getById(postId).orElse(null);
        assertNotNull(postObtained);

        assertEquals(postObtained.getTitle(), "new title");
    }

    @Test
    void deletePost_shouldDeletePost() {
        PostEntity postEntity = postRepository.getById(1L).orElse(null);
        assertNotNull(postEntity);
        postRepository.delete(postEntity);
        PostEntity deletedEntity = postRepository.getById(1L).orElse(null);
        assertNull(deletedEntity);
    }

    @Test
    void incrementLike_shouldIncrementLikes() {
        PostEntity postBefore = postRepository.getById(1L).orElse(null);
        assertNotNull(postBefore);
        postRepository.incrementLikes(postBefore);
        PostEntity postAfter = postRepository.getById(1L).orElse(null);
        assertNotNull(postAfter);
        assertEquals(1, postAfter.getLikesCount() - postBefore.getLikesCount());
    }

    @Test
    void existsById_shouldReturnIfPostExists() {
        assertTrue(postRepository.existsById(1L));
    }

    @Test
    void findAllWithTagsAndComments_shouldFilterPostsBySearchCriteriaAndTitle() {
        String searchString = "#bad_tag random";
        SearchCriteria searchCriteria = SearchCriteriaParser.parse(searchString);
        List<PostEntity> posts = postRepository.findAllWithTagsAndComments(searchCriteria, 10, 1);
        assertEquals(1, posts.size());
        PostEntity post = posts.getFirst();
        assertTrue(post.getTitle().contains("random"));
    }

}
