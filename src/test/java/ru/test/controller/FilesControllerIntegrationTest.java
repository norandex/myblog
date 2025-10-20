package ru.test.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ru.test.project.WebConfiguration;
import ru.test.project.configuration.DataSourceConfiguration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringJUnitConfig(classes = {
        DataSourceConfiguration.class,
        WebConfiguration.class,
})
@WebAppConfiguration
@TestPropertySource(locations = "classpath:test-application.properties")
public class FilesControllerIntegrationTest {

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
        jdbcTemplate.execute("ALTER TABLE comments ALTER COLUMN id RESTART WITH 4");
    }

    @Test
    void uploadAndDownloadFile_success() throws Exception {
        byte[] pngStub = new byte[]{(byte) 137, 80, 78, 71};
        MockMultipartFile file = new MockMultipartFile("image", "avatar.png", "image/png", pngStub);

        mockMvc.perform(multipart("/api/posts/1/image")
                        .file(file)
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        }))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/posts/1/image"))
                .andExpect(status().isOk())
                .andExpect(content().bytes(pngStub));

    }
}
