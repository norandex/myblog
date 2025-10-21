package ru.test.project.model;

import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
public class SearchCriteria {
    private String titleSearch;
    private Set<String> tags = new HashSet<>();
}
