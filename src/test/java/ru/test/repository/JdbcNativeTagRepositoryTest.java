package ru.test.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import ru.test.project.configuration.DataSourceConfiguration;
import ru.test.project.entity.TagEntity;
import ru.test.project.repository.TagRepository;
import ru.test.project.repository.impl.JdbcNativeTagRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringJUnitConfig(classes = {DataSourceConfiguration.class, JdbcNativeTagRepository.class})
@TestPropertySource(locations = "classpath:test-application.properties")
public class JdbcNativeTagRepositoryTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TagRepository tagRepository;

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
    void findByName_shouldFindEntityWithRequiredName() {
        String requiredName = "another_tag";

        TagEntity tag = tagRepository.findByNameOrCreate(requiredName);

        assertNotNull(tag);
        assertEquals("another_tag", tag.getName());
    }

    @Test
    void create_shouldCreateEntityWithGivenName() {
        String requiredName = "given_tag";

        TagEntity tag = tagRepository.findByNameOrCreate(requiredName);

        assertNotNull(tag);
        assertEquals("given_tag", tag.getName());
    }

}
