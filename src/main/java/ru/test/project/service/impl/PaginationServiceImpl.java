package ru.test.project.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.springframework.stereotype.Service;
import ru.test.project.model.PagingInfoEntity;
import ru.test.project.model.SearchCriteria;
import ru.test.project.repository.PostRepository;
import ru.test.project.service.PaginationService;

@Service
@RequiredArgsConstructor
@ToString
public class PaginationServiceImpl implements PaginationService {

    private final PostRepository postRepository;

    @Override
    public PagingInfoEntity getPagingInfo(SearchCriteria search, Integer pageSize, Integer pageNumber) {
        int totalPosts = postRepository.countPosts(search);
        int lastPage = (int) Math.ceil((double) totalPosts / pageSize);
        boolean hasNext = pageNumber < lastPage;
        boolean hasPrevious = pageNumber > 1;
        return new PagingInfoEntity(pageNumber, pageSize, lastPage, hasNext, hasPrevious);
    }
}
