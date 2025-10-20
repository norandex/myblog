package ru.test.project.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.test.project.service.PostAttachmentService;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class FilesController {

    private final PostAttachmentService postAttachmentService;

    @PutMapping(value = "/{id}/image")
    public ResponseEntity<String> uploadFile(@PathVariable("id") Long id,
                                             @RequestParam("image") MultipartFile file) {
        postAttachmentService.upload(file, id);
        return ResponseEntity.ok("Файл загружен");
    }

    @GetMapping(value = "/{id}/image")
    public ResponseEntity<byte[]> downloadFile(@PathVariable("id") Long id) {
        byte[] file = postAttachmentService.download(id);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(file);
    }

}
