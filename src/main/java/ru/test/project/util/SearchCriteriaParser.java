package ru.test.project.util;

import ru.test.project.model.SearchCriteria;

import java.util.ArrayList;
import java.util.List;

public class SearchCriteriaParser {
    public static SearchCriteria parse(String queryString) {

        SearchCriteria criteria = new SearchCriteria();

        if (queryString == null || queryString.trim().isEmpty()) {
            return criteria;
        }

        String[] words = queryString.trim().split("\\s+");
        List<String> titleWords = new ArrayList<>();

        for (String word : words) {
            if (word.isEmpty()) continue;

            if (word.startsWith("#")) {
                String tagName = word.substring(1).trim();
                if (!tagName.isEmpty()) {
                    criteria.getTags().add(tagName);
                }
            } else {
                titleWords.add(word);
            }
        }

        if (!titleWords.isEmpty()) {
            criteria.setTitleSearch(String.join(" ", titleWords));
        }
        return criteria;
    }
}
