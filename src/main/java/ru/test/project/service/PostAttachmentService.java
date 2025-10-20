package ru.test.project.service;

import org.springframework.web.multipart.MultipartFile;

public interface PostAttachmentService {

    void upload(MultipartFile multipartFile, Long postId);

    byte[] download(Long postId);

}
