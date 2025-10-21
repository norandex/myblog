package ru.test.project.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.test.project.dto.PostCreateDto;
import ru.test.project.dto.PostShortDto;
import ru.test.project.dto.PostUpdateDto;
import ru.test.project.entity.PostEntity;
import ru.test.project.entity.TagEntity;
import ru.test.project.exception.RecordNotFoundException;
import ru.test.project.mapper.PostMapper;
import ru.test.project.model.SearchCriteria;
import ru.test.project.repository.PostRepository;
import ru.test.project.repository.TagRepository;
import ru.test.project.service.PostService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final TagRepository tagRepository;
    private final PostMapper postMapper;

    @Override
    public List<PostShortDto> getAll(SearchCriteria searchCriteria, Integer pageSize, Integer pageNumber) {
        return postRepository.findAllWithTagsAndComments(searchCriteria, pageSize, pageNumber).stream()
                .map(postMapper::toShortDto)
                .toList();
    }

    @Override
    public PostShortDto getById(Long id) {
        return postMapper.toShortDto(getEntityById(id));
    }

    @Override
    public PostShortDto addPost(PostCreateDto createPost) {

        List<TagEntity> tagEntities = findTagByNameOrCreate(createPost.getTags());

        PostEntity post = postMapper.toPostEntity(createPost);
        post.setTags(tagEntities);
        post.setLikesCount(0L);
        return postMapper.toShortDto(postRepository.create(post));
    }

    @Override
    public PostShortDto editPost(Long id, PostUpdateDto updateDto) {
        PostEntity postEntity = getEntityById(id);
        postEntity.setText(updateDto.getText());
        postEntity.setTitle(updateDto.getTitle());
        updateTags(postEntity, updateDto.getTags());
        postRepository.update(postEntity);
        return postMapper.toShortDto(postEntity);
    }

    @Override
    public void deletePost(Long id) {
        PostEntity postEntity = getEntityById(id);
        postRepository.delete(postEntity);
    }

    @Override
    public PostShortDto likePost(Long id) {
        PostEntity postEntity = postRepository.incrementLikes(getEntityById(id));
        postEntity.setLikesCount(postEntity.getLikesCount() + 1);
        return postMapper.toShortDto(postEntity);
    }

    @Override
    public Boolean existsById(Long id) {
        return postRepository.existsById(id);
    }

    public PostEntity getEntityById(Long id) {
        Optional<PostEntity> postEntity = postRepository.getById(id);
        if (postEntity.isPresent()) {
            return postEntity.get();
        } else {
            throw new RecordNotFoundException(PostEntity.class, "id", id);
        }
    }

    private List<TagEntity> findTagByNameOrCreate(List<String> tags) {
        return tags.stream()
                .map(tagRepository::findByNameOrCreate)
                .toList();
    }

    private void updateTags(PostEntity postEntity, List<String> tags) {
        List<TagEntity> tagEntities = findTagByNameOrCreate(tags);
        postEntity.setTags(tagEntities);
    }

}
