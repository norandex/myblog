package ru.test.unit;

import org.junit.jupiter.api.Test;
import ru.test.project.model.SearchCriteria;
import ru.test.project.util.SearchCriteriaParser;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SearchCriteriaParserTest {

    @Test
    void testParse_TagsOnly() {
        String input = "#tag1 #tag2";
        SearchCriteria searchCriteria = SearchCriteriaParser.parse(input);

        assertIterableEquals(searchCriteria.getTags(), List.of("tag1", "tag2"));
        assertNull(searchCriteria.getTitleSearch());
    }

    @Test
    void testParse_TitleOnly() {
        String input = " test string ";
        SearchCriteria searchCriteria = SearchCriteriaParser.parse(input);
        assertTrue(searchCriteria.getTags().isEmpty());

        assertEquals("test string", searchCriteria.getTitleSearch());
    }

    @Test
    void testParse_TitleAndTags() {
        String input = "#tag1 #tag2 test string ";
        SearchCriteria searchCriteria = SearchCriteriaParser.parse(input);
        assertIterableEquals(searchCriteria.getTags(), List.of("tag1", "tag2"));
        assertEquals("test string", searchCriteria.getTitleSearch());
    }

}
