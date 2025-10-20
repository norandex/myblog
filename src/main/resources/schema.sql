DROP TABLE IF EXISTS post_tags;
DROP TABLE IF EXISTS tags;
DROP TABLE IF EXISTS comments;
DROP TABLE IF EXISTS posts;

create table if not exists posts (
    id BIGINT AUTO_INCREMENT  primary key,
    title VARCHAR(255) not null,
    text TEXT not null,
    likes_count integer not null default 0,
    image_file VARCHAR(255)
);

create table if not exists comments (
    id BIGINT AUTO_INCREMENT primary key,
    post_id BIGINT AUTO_INCREMENT not null,
    text TEXT not null,
    FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE
);

create table if not exists tags (
    id BIGINT AUTO_INCREMENT primary key,
    name VARCHAR(50) not null unique
);

create table if not exists post_tags (
    post_id int not null,
    tag_id int not null,
    PRIMARY KEY (post_id, tag_id),
    FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE,
    FOREIGN KEY (tag_id) REFERENCES tags(id) ON DELETE CASCADE
);