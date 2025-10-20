package ru.test.project.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PostUpdateDto {

    @NotNull(message = "Title is required")
    private String title;

    @NotNull(message = "Text is required")
    private String text;

    @NotNull(message = "tags are required")
    private List<String> tags;
}
