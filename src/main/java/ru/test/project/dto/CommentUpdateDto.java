package ru.test.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentUpdateDto {
    @NotNull
    private Long id;

    @NotNull
    @NotBlank
    private String text;

    @NotNull
    private Long postId;
}
