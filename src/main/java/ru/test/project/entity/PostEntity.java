package ru.test.project.entity;

import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
public class PostEntity {
    private Long id;
    private String title;
    private String text;
    private String imagePath;
    private Long likesCount;
    private List<CommentEntity> comments = new ArrayList<>();
    private List<TagEntity> tags = new ArrayList<>();

    public PostEntity(Long id, String title, String text, Long likesCount, String imagePath) {
        this.id = id;
        this.title = title;
        this.text = text;
        this.likesCount = likesCount;
        this.imagePath = imagePath;
    }

    public void addComment(CommentEntity comment) {
        this.comments.add(comment);
    }

    public void addTag(TagEntity tag) {
        this.tags.add(tag);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PostEntity that = (PostEntity) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(title, that.title) &&
                Objects.equals(text, that.text);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, text);
    }
}


