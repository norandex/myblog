package ru.test.project.repository.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.test.project.entity.TagEntity;
import ru.test.project.repository.TagRepository;

@Repository
@RequiredArgsConstructor
public class JdbcNativeTagRepository implements TagRepository {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public TagEntity findByNameOrCreate(String name) {
        TagEntity existingTag = findByName(name);
        if (existingTag != null) {
            return existingTag;
        }
        TagEntity newTag = new TagEntity();
        newTag.setName(name);

        return create(newTag);
    }

    @Override
    public TagEntity findByName(String name) {
        String sql = "SELECT id, name FROM tags WHERE name = ?";
        try {
            return jdbcTemplate.queryForObject(
                    sql,
                    (rs, rowNum) -> new TagEntity(rs.getLong("id"), rs.getString("name")),
                    name
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public TagEntity create(TagEntity newTag) {
        jdbcTemplate.update("insert into tags(name) values(?)",
                newTag.getName());
        return findByName(newTag.getName());
    }

}
