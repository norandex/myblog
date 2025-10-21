package ru.test.project.model;

public record PagingInfoEntity(Integer pageNumber,
                               Integer pageSize,
                               Integer lastPage,
                               Boolean hasNext,
                               Boolean hasPrevious) {
}
