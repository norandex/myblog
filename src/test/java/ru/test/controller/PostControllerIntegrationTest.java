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

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringJUnitConfig(classes = {
        DataSourceConfiguration.class,
        WebConfiguration.class,
})
@WebAppConfiguration
@TestPropertySource(locations = "classpath:test-application.properties")
public class PostControllerIntegrationTest {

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
    void getPosts_returnsJsonArray() throws Exception {
        mockMvc.perform(get("/api/posts?search=&pageSize=1&pageNumber=3"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.lastPage").value(4))
                .andExpect(jsonPath("$.hasPrev").value("true"))
                .andExpect(jsonPath("$.hasNext").value("true"))
                .andExpect(jsonPath("$.posts[0].id").value(3))
                .andExpect(jsonPath("$.posts[0].title").value("another theme"))
                .andExpect(jsonPath("$.posts[0].likesCount").value(0))
                .andExpect(jsonPath("$.posts[0].commentsCount").value(1))
                .andExpect(jsonPath("$.posts[0].tags").isArray())
                .andExpect(jsonPath("$.posts[0].tags.length()").value(1));
    }

    @Test
    void getPosts_SearchTagsAndTtitle() throws Exception {
        mockMvc.perform(get("/api/posts")
                        .param("search", "#nice_tag another")
                        .param("pageSize", "1")
                        .param("pageNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.posts[0].id").value(3))
                .andExpect(jsonPath("$.posts[0].title").value("another theme"))
                .andExpect(jsonPath("$.posts[0].likesCount").value(0))
                .andExpect(jsonPath("$.posts[0].commentsCount").value(1))
                .andExpect(jsonPath("$.posts[0].tags").isArray())
                .andExpect(jsonPath("$.posts[0].tags.length()").value(1));
    }


    @Test
    void createPost_acceptsJson_andPersists() throws Exception {
        String json = """
                {"title": "post title", "text": "new post text", "tags": ["news_tag"]}
                """;
        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.title").value("post title"))
                .andExpect(jsonPath("$.text").value("new post text"))
                .andExpect(jsonPath("$.tags").isArray())
                .andExpect(jsonPath("$.tags").value(contains("news_tag")))
                .andExpect(jsonPath("$.likesCount").value(0))
                .andExpect(jsonPath("$.commentsCount").value(0));
    }

    @Test
    void getPostById_SearchTagsAndTtitle() throws Exception {
        mockMvc.perform(get("/api/posts/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("random title 1"))
                .andExpect(jsonPath("$.likesCount").value(10))
                .andExpect(jsonPath("$.commentsCount").value(2))
                .andExpect(jsonPath("$.tags").isArray())
                .andExpect(jsonPath("$.tags.length()").value(2));
    }

    @Test
    void deletePost_noContent() throws Exception {
        mockMvc.perform(delete("/api/posts/1"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/posts/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void editPost_acceptsJson_andPersists() throws Exception {
        String json = """
                  {
                    "id": 3,
                    "title": "edited post",
                    "text": "edited text",
                    "tags": ["tag_1", "tag_2"]
                  }
                """;
        mockMvc.perform(put("/api/posts/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.title").value("edited post"))
                .andExpect(jsonPath("$.text").value("edited text"))
                .andExpect(jsonPath("$.tags").isArray())
                .andExpect(jsonPath("$.tags").value(contains("tag_1", "tag_2")))
                .andExpect(jsonPath("$.likesCount").value(0))
                .andExpect(jsonPath("$.commentsCount").value(1));
    }

    @Test
    void likePost() throws Exception {
        mockMvc.perform(post("/api/posts/1/likes"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/posts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.likesCount").value(11));
    }

}
