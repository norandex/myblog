package ru.test.project.repository.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.test.project.entity.CommentEntity;
import ru.test.project.entity.TagEntity;
import ru.test.project.entity.PostEntity;
import ru.test.project.model.SearchCriteria;
import ru.test.project.repository.PostRepository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Slf4j
public class JdbcNativePostRepository implements PostRepository {

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public List<PostEntity> findAllWithTagsAndComments(SearchCriteria search, Integer pageSize, Integer pageNumber) {
        List<PostEntity> posts = findAll(search, pageSize, pageNumber);
        if (posts.isEmpty()) {
            return posts;
        }

        Map<Long, PostEntity> postsMap = posts.stream()
                .collect(Collectors.toMap(PostEntity::getId, Function.identity()));

        addTagsToPosts(postsMap);
        addCommentsToPosts(postsMap);

        return posts;
    }

    public List<PostEntity> findAll(SearchCriteria search, Integer pageSize, Integer pageNumber) {
        StringBuilder sql = new StringBuilder();
        Map<String, Object> params = new HashMap<>();

        sql.append("SELECT DISTINCT p.* FROM posts p");
        if (search.getTags() != null && !search.getTags().isEmpty()) {
            sql.append(" INNER JOIN (")
                    .append("   SELECT pt.post_id ")
                    .append("   FROM post_tags pt ")
                    .append("   INNER JOIN tags t ON pt.tag_id = t.id ")
                    .append("   WHERE t.name IN (:tags) ")
                    .append("   GROUP BY pt.post_id ")
                    .append("   HAVING COUNT(DISTINCT t.name) = :tagCount ")
                    .append(" ) filtered_posts ON p.id = filtered_posts.post_id");

            params.put("tags", search.getTags());
            params.put("tagCount", search.getTags().size());
        }

        if (search.getTitleSearch() != null && !search.getTitleSearch().isEmpty()) {
            sql.append(" WHERE LOWER(p.title) LIKE LOWER(:title)");
            params.put("title", "%" + search.getTitleSearch().trim() + "%");
        }

        sql.append(" ORDER BY p.id LIMIT :pageSize OFFSET :offset ");

        params.put("pageSize", pageSize);
        params.put("offset", (pageNumber - 1) * pageSize);
        return namedParameterJdbcTemplate.query(
                sql.toString(),
                params,
                (rs, rowNum) -> new PostEntity(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("text"),
                        rs.getLong("likes_count"),
                        rs.getString("image_file")
                )
        );
    }

    @Override
    public List<PostEntity> getAll() {
        return jdbcTemplate.query(
                "select p.* from posts p",
                (rs, rowNum) -> new PostEntity(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("text"),
                        rs.getLong("likes_count"),
                        rs.getString("image_file")
                ));
    }

    @Override
    public PostEntity create(PostEntity newPost) {
        String sql = "insert into posts(title, text, likes_count, image_file) values(?,?,?,?);";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, newPost.getTitle());
            ps.setString(2, newPost.getText());
            ps.setLong(3, newPost.getLikesCount());
            ps.setString(4, newPost.getImagePath());
            return ps;
        }, keyHolder);

        Long generatedId = keyHolder.getKey().longValue();
        newPost.setId(generatedId);

        addRecordsToJoinTable(newPost);
        addCommentsToPosts(newPost);

        return newPost;
    }

    @Override
    public Integer countPosts(SearchCriteria search) {
        StringBuilder sql = new StringBuilder();
        Map<String, Object> params = new HashMap<>();

        sql.append("SELECT COUNT(*) FROM posts p");
        if (search.getTags() != null && !search.getTags().isEmpty()) {
            sql.append(" INNER JOIN (")
                    .append("   SELECT pt.post_id ")
                    .append("   FROM post_tags pt ")
                    .append("   INNER JOIN tags t ON pt.tag_id = t.id ")
                    .append("   WHERE t.name IN (:tags) ")
                    .append("   GROUP BY pt.post_id ")
                    .append("   HAVING COUNT(DISTINCT t.name) = :tagCount ")
                    .append(" ) filtered_posts ON p.id = filtered_posts.post_id");

            params.put("tags", search.getTags());
            params.put("tagCount", search.getTags().size());
        }

        if (search.getTitleSearch() != null && !search.getTitleSearch().isEmpty()) {
            sql.append(" WHERE LOWER(p.title) LIKE LOWER(:title)");
            params.put("title", "%" + search.getTitleSearch().trim() + "%");
        }

        return namedParameterJdbcTemplate.queryForObject(sql.toString(), params, Integer.class);
    }

    @Override
    public Optional<PostEntity> getById(Long id) {
        String sql = "SELECT p.* " +
                "FROM posts p " +
                "WHERE p.id = :id";

        Map<String, Object> params = Map.of("id", id);

        try {
            PostEntity post = namedParameterJdbcTemplate.queryForObject(
                    sql,
                    params,
                    (rs, rowNum) -> new PostEntity(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getString("text"),
                            rs.getLong("likes_count"),
                            rs.getString("image_file")
                    ));
            addTagsToPosts(post);
            addCommentsToPosts(post);
            return Optional.ofNullable(post);
        } catch (EmptyResultDataAccessException e) {
                return Optional.empty();
        }
    }

    @Override
    public Boolean existsById(Long id) {
        String sql = "SELECT COUNT(1) FROM posts WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    @Override
    public PostEntity update(PostEntity postEntity) {
        String sql = "UPDATE posts SET text = ?, title = ? WHERE id = ?";
        jdbcTemplate.update(sql,
                postEntity.getText(),
                postEntity.getTitle(),
                postEntity.getId()
        );
        return postEntity;
    }

    @Override
    public PostEntity updateImage(PostEntity postEntity) {
        String sql = "UPDATE posts SET image_file = ? where id = ?";
        jdbcTemplate.update(sql,
                postEntity.getImagePath(),
                postEntity.getId()
        );
        return postEntity;
    }

    @Override
    public void delete(PostEntity postEntity) {
        deleteRecordsFromJoinTable(postEntity);
        deleteComments(postEntity);
        String sql = "DELETE FROM posts WHERE id = ?";
        jdbcTemplate.update(sql, postEntity.getId());
    }

    @Override
    public PostEntity incrementLikes(PostEntity postEntity) {
        String sql = "UPDATE posts SET likes_count = likes_count + 1 WHERE id = ?";
        jdbcTemplate.update(sql, postEntity.getId());
        return postEntity;
    }

    private void addTagsToPosts(Map<Long, PostEntity> postsMap) {
        String sql = "SELECT pt.post_id, t.name, t.id " +
                "FROM post_tags pt " +
                "JOIN tags t ON pt.tag_id = t.id " +
                "WHERE pt.post_id IN (:postIds)";

        Map<String, Object> params = Map.of("postIds", postsMap.keySet());

        namedParameterJdbcTemplate.query(
                sql,
                params,
                (rs -> {
                    PostEntity post = postsMap.get(rs.getLong("post_id"));
                    TagEntity tag = new TagEntity(rs.getLong("id"), rs.getString("name"));
                    post.addTag(tag);
                }));

    }

    private void addCommentsToPosts(Map<Long, PostEntity> postsMap) {
        String sql = "SELECT id, post_id, text " +
                "FROM comments " +
                "WHERE post_id IN (:postIds)";

        Map<String, Object> params = Map.of("postIds", postsMap.keySet());

        namedParameterJdbcTemplate.query(
                sql,
                params,
                rs -> {
                    PostEntity post = postsMap.get(rs.getLong("post_id"));
                    CommentEntity comment = new CommentEntity(rs.getLong("id"),
                            post,
                            rs.getString("text"));
                    post.addComment(comment);
                });
    }

    private void addCommentsToPosts(PostEntity post) {
        addCommentsToPosts(Map.of(post.getId(), post));
    }

    private void addTagsToPosts(PostEntity post) {
        addTagsToPosts(Map.of(post.getId(), post));
    }

    private void addRecordsToJoinTable(PostEntity postEntity) {
        for (TagEntity te: postEntity.getTags()) {
            jdbcTemplate.update("insert into post_tags(post_id, tag_id) values(?, ?)",
                    postEntity.getId(), te.getId());
        }
    }

    private void deleteRecordsFromJoinTable(PostEntity postEntity) {
        String sql = "DELETE FROM post_tags WHERE post_id = ?";
        jdbcTemplate.update(sql, postEntity.getId());
    }

    private void deleteComments(PostEntity postEntity) {
        String sql = "DELETE FROM comments WHERE post_id = ?";
        jdbcTemplate.update(sql, postEntity.getId());
    }

}
