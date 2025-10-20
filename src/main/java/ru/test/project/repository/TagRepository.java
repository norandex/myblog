package ru.test.project.repository;

import ru.test.project.entity.TagEntity;

public interface TagRepository {

    TagEntity findByNameOrCreate(String name);

    TagEntity findByName(String name);

    TagEntity create(TagEntity newTag);

}
