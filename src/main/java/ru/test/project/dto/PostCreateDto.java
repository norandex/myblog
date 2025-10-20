package ru.test.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PostCreateDto {
    @NotNull(message = "title must not be null")
    @NotBlank(message = "title must not be blank")
    private String title;
    @NotNull(message = "text must not be null")
    @NotBlank(message = "text must not be blank")
    private String text;
    @NotNull(message = "tags must not be null")
    private List<String> tags;
}
