// PostListResponse.java
package com.example.board_backend.dto.response;

import java.util.List;

public record PostListResponse(
        List<PostSummary> posts,
        int totalPages,
        int currentPage
) {}