package ru.test.project.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ru.test.project.dto.PostCreateDto;
import ru.test.project.dto.PostShortDto;
import ru.test.project.dto.PostUpdateDto;
import ru.test.project.model.PagingInfoEntity;
import ru.test.project.model.SearchCriteria;
import ru.test.project.service.PaginationService;
import ru.test.project.service.PostService;
import ru.test.project.util.SearchCriteriaParser;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Slf4j
public class PostController {

    private final PostService postService;
    private final PaginationService paginationService;

    @GetMapping("/posts")
    public Map<String, Object> getPosts(@RequestParam(name = "search", required = false, defaultValue = "") String search,
                                        @RequestParam(name = "pageSize", required = false, defaultValue = "10") Integer pageSize,
                                        @RequestParam(name = "pageNumber", required = false, defaultValue = "1") Integer pageNumber) {
        SearchCriteria searchCriteria = SearchCriteriaParser.parse(search);
        List<PostShortDto> posts = postService.getAll(searchCriteria, pageSize, pageNumber);
        Map<String, Object> response = new HashMap<>();
        response.put("posts", posts);
        PagingInfoEntity pagingInfo = paginationService.getPagingInfo(searchCriteria, pageSize, pageNumber);
        response.put("hasNext", pagingInfo.hasNext());
        response.put("hasPrev", pagingInfo.hasPrevious());
        response.put("lastPage", pagingInfo.lastPage());
        return response;
    }

    @GetMapping("/posts/{id}")
    public PostShortDto getById(@PathVariable(name = "id") Long id) {
        return postService.getById(id);
    }

    @PostMapping("/posts")
    public PostShortDto addPost(@RequestBody @Valid PostCreateDto post) {
        return postService.addPost(post);
    }

    @PutMapping("/posts/{id}")
    public PostShortDto editPost(@PathVariable(name = "id") Long id, @RequestBody PostUpdateDto post) {
        return postService.editPost(id, post);
    }

    @DeleteMapping("/posts/{id}")
    public void deletePost(@PathVariable(name = "id") Long id) {
        postService.deletePost(id);
    }

    @PostMapping("/posts/{id}/likes")
    public PostShortDto likePost(@PathVariable(name = "id") Long id) {
        return postService.likePost(id);
    }
}
