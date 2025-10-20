package ru.test.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ru.test.project.WebConfiguration;
import ru.test.project.configuration.DataSourceConfiguration;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringJUnitConfig(classes = {
        DataSourceConfiguration.class,
        WebConfiguration.class,
})
@WebAppConfiguration
@TestPropertySource(locations = "classpath:test-application.properties")
public class CommentControllerIntegrationTest {

    @Autowired
    private WebApplicationContext wac;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {

        mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();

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
                    INSERT INTO COMMENTS (id, post_id, text)
                    VALUES (1, 1, 'nice comment')
                """);
        jdbcTemplate.execute("""
                    INSERT INTO COMMENTS (id, post_id, text)
                    VALUES (2, 1, 'not nice comment')
                """);
        jdbcTemplate.execute("""
                    INSERT INTO COMMENTS (id, post_id, text)
                    VALUES (3, 2, 'another comment')
                """);
        jdbcTemplate.execute("""
                    INSERT INTO COMMENTS (id, post_id, text)
                    VALUES (4, 3, 'bad comment')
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
        jdbcTemplate.execute("ALTER TABLE comments ALTER COLUMN id RESTART WITH 5");
    }

    @Test
    void getCommentsOfPost_returnsJsonArray() throws Exception {
        mockMvc.perform(get("/api/posts/1/comments"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void getPostCommentById_returnsJson() throws Exception {
        mockMvc.perform(get("/api/posts/1/comments/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.text").value("nice comment"));
    }

    @Test
    void addComment_returnsJson() throws Exception {
        String json = """
                  {
                    "text": "new comment",
                    "postId": 1
                  }
                """;
        mockMvc.perform(post("/api/posts/1/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.text").value("new comment"))
                .andExpect(jsonPath("$.postId").value(1));
    }


    @Test
    void editComment_acceptsJson_andPersists() throws Exception {
        String json = """
                  {
                    "id": 2,
                    "text": "edited comment 2",
                    "postId": 1
                  }
                """;
        mockMvc.perform(put("/api/posts/1/comments/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.text").value("edited comment 2"))
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.postId").value(1));
    }

    @Test
    void deleteComment_noContent() throws Exception {
        mockMvc.perform(delete("/api/posts/1/comments/1"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/posts/1/comments/1"))
                .andExpect(status().isNotFound());
    }

}


