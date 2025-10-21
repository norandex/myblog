package ru.test.project.service;

import ru.test.project.model.PagingInfoEntity;
import ru.test.project.model.SearchCriteria;

public interface PaginationService {

    PagingInfoEntity getPagingInfo(SearchCriteria search, Integer pageSize, Integer pageNumber);

}
