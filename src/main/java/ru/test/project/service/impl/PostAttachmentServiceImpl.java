package ru.test.project.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import ru.test.project.entity.PostEntity;
import ru.test.project.exception.RecordNotFoundException;
import ru.test.project.exception.StorageException;
import ru.test.project.exception.StorageIOException;
import ru.test.project.repository.PostRepository;
import ru.test.project.service.PostAttachmentService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.UUID;

@Service
public class PostAttachmentServiceImpl implements PostAttachmentService {

    @Value("${app.upload.dir:uploads/}")
    private final String fileDir;

    private final PostRepository postRepository;

    public PostAttachmentServiceImpl(
            @Value("${app.upload.dir:uploads/}") String fileDir,
            PostRepository postRepository) {
        this.fileDir = fileDir;
        this.postRepository = postRepository;
    }

    @Override
    public void upload(MultipartFile file, Long postId) {
        try {
            PostEntity post = postRepository.getById(postId)
                    .orElseThrow(() -> new RecordNotFoundException(PostEntity.class, "id", postId));
            Path uploadDir = Paths.get(fileDir);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            String originalFileName = file.getOriginalFilename();
            String fileExtension = getFileExtension(originalFileName);
            String uniqueFileName = UUID.randomUUID() + fileExtension;
            Path filePath = uploadDir.resolve(uniqueFileName);
            file.transferTo(filePath);
            post.setImagePath(uniqueFileName);
            postRepository.updateImage(post);
        } catch (IOException e) {
            throw new StorageIOException("Ошибка при сохранении изображения поста");
        }
    }

    @Override
    public byte[] download(Long postId) {
        try {
            PostEntity post = postRepository.getById(postId)
                    .orElseThrow(() -> new RecordNotFoundException(PostEntity.class, "id", postId));
            if (post.getImagePath() == null || post.getImagePath().isEmpty()) {
                throw new StorageException("Изображение не найдено");
            }
            String filename = post.getImagePath();
            Path filePath = Paths.get(fileDir).resolve(filename).normalize();
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    private String getFileExtension(String fileName) {
        return fileName != null && fileName.contains(".")
                ? fileName.substring(fileName.lastIndexOf("."))
                : "";
    }

}
