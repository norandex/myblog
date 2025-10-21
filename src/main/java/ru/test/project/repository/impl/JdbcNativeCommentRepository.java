package ru.test.project.repository.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.test.project.entity.CommentEntity;
import ru.test.project.repository.CommentRepository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class JdbcNativeCommentRepository implements CommentRepository {

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Override
    public List<CommentEntity> getPostComments(Long postId) {
        String sql = "SELECT id, text, post_id FROM comments WHERE post_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            CommentEntity comment = new CommentEntity();
            comment.setId(rs.getLong("id"));
            comment.setText(rs.getString("text"));
            comment.setPostId(rs.getLong("post_id"));
            return comment;
        }, postId);
    }

    @Override
    public Optional<CommentEntity> getCommentById(Long commentId) {
        String sql = "SELECT id, text, post_id FROM comments WHERE id = ?";
        try {
            CommentEntity comment = jdbcTemplate.queryForObject(
                    sql,
                    (rs, rowNum) -> {
                        CommentEntity comm = new CommentEntity();
                        comm.setId(rs.getLong("id"));
                        comm.setText(rs.getString("text"));
                        comm.setPostId(rs.getLong("post_id"));
                        return comm;
                    }, commentId
            );
            return Optional.ofNullable(comment);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public CommentEntity addCommentToPost(Long postId, CommentEntity comment) {
        String sql = "INSERT INTO comments (post_id, text) VALUES (?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql, new String[]{"id"});
            ps.setLong(1, comment.getPostId());
            ps.setString(2, comment.getText());
            return ps;
        }, keyHolder);

        Long generatedId = keyHolder.getKey().longValue();
        comment.setId(generatedId);
        return comment;
    }

    @Override
    public void deleteById(Long commentId) {
        String sql = "DELETE FROM comments WHERE id = ?";
        jdbcTemplate.update(sql, commentId);
    }

    @Override
    public Boolean existsById(Long commentId) {
        String sql = "SELECT COUNT(1) FROM comments WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, commentId);
        return count != null && count > 0;
    }

    @Override
    public CommentEntity update(CommentEntity commentEntity) {
        String sql = "UPDATE comments SET text = ? WHERE id = ?";
        jdbcTemplate.update(sql,
                commentEntity.getText(),
                commentEntity.getId()
        );
        return commentEntity;
    }
}
