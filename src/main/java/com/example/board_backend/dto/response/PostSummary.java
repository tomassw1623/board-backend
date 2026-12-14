package com.example.board_backend.dto.response;

import java.time.LocalDateTime;

public record PostSummary(Long id, String title, String author, Integer views,
                          LocalDateTime createdAt, String category, long commentCount, long likeCount) {}
