package com.example.board_backend.dto.request;

public record PostFilter(String keyword, String field, String sort, String category, Long memberId) {}
