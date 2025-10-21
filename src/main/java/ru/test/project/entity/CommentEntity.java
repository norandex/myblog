package ru.test.project.entity;

import lombok.*;

import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommentEntity {
    private Long id;
    private PostEntity postEntity;
    private Long postId;
    private String text;

    public CommentEntity(Long id, PostEntity postEntity, String text) {
        this.id = id;
        this.postEntity = postEntity;
        this.text = text;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CommentEntity comment = (CommentEntity) o;
        return Objects.equals(id, comment.id)
                && Objects.equals(postId, comment.postId)
                && Objects.equals(text, comment.text);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, postId, text);
    }
}
