package com.example.board_backend.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class Post {
    private Long id;
    private String category;
    private byte[] image;
    private boolean removeImage;
    private boolean hasImage;
    private long likeCount;
    private long commentCount;
    private Long memberId;
    private String title;
    private String content;
    private String author;
    private Integer views;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}