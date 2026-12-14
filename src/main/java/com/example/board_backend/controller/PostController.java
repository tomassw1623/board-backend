package com.example.board_backend.controller;

import com.example.board_backend.config.AuthSupport;
import com.example.board_backend.dto.Member;
import com.example.board_backend.dto.request.PostCreateRequest;
import com.example.board_backend.dto.request.PostFilter;
import com.example.board_backend.dto.request.PostUpdateRequest;
import com.example.board_backend.dto.response.PostListResponse;
import com.example.board_backend.dto.response.PostResponse;
import com.example.board_backend.dto.response.PostSummary;
import com.example.board_backend.service.MemberService;
import com.example.board_backend.service.PostService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final MemberService memberService;

    public PostController(PostService postService, MemberService memberService) {
        this.postService = postService;
        this.memberService = memberService;
    }

    @GetMapping
    public PostListResponse getPosts(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "all") String field,
            @RequestParam(defaultValue = "latest") String sort,
            @RequestParam(defaultValue = "") String category,
            @RequestParam(defaultValue = "false") boolean mine,
            HttpServletRequest request) {

        PostFilter filter = new PostFilter(keyword.trim(), field, sort, category,
                mine ? AuthSupport.requireLoginId(request) : null);
        size = Math.min(Math.max(size, 1), 100);
        int totalPages = postService.getTotalPages(filter, size);
        page = Math.min(Math.max(page, 1), totalPages);
        int offset = (page - 1) * size;

        List<PostSummary> posts = postService.getPosts(filter, size, offset);

        return new PostListResponse(posts, totalPages, page);
    }

    @GetMapping("/{id}")
    public PostResponse getPostById(@PathVariable Long id, HttpSession session) {
        synchronized (session) {
            String key = "viewed:" + id;
            if (session.getAttribute(key) != null) return postService.detail(id);
            PostResponse result = postService.getPostAndIncreaseViews(id);
            session.setAttribute(key, true);
            return result;
        }
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> image(@PathVariable Long id) {
        byte[] bytes = postService.image(id);
        return ResponseEntity.ok()
                .header("Content-Type", bytes[0] == (byte) 0x89 ? "image/png" : "image/jpeg")
                .header("Cache-Control", "no-store").body(bytes);
    }

    @GetMapping("/{id}/like")
    public boolean liked(@PathVariable Long id, HttpServletRequest request) {
        return postService.liked(id, AuthSupport.requireLoginId(request));
    }

    @PutMapping("/{id}/like")
    public void like(@PathVariable Long id, HttpServletRequest request) {
        postService.setLike(id, AuthSupport.requireLoginId(request), true);
    }

    @DeleteMapping("/{id}/like")
    public void unlike(@PathVariable Long id, HttpServletRequest request) {
        postService.setLike(id, AuthSupport.requireLoginId(request), false);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createPost(@Valid @RequestBody PostCreateRequest request,
                           HttpServletRequest httpRequest) {
        Member member = memberService.getMember(AuthSupport.requireLoginId(httpRequest));
        postService.createPost(member, request);
    }

    @PutMapping("/{id}")
    public PostResponse updatePost(@PathVariable Long id,
                                   @Valid @RequestBody PostUpdateRequest request,
                                   HttpServletRequest httpRequest) {
        Long loginMemberId = AuthSupport.requireLoginId(httpRequest);
        return postService.updatePost(id, loginMemberId, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePost(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long loginMemberId = AuthSupport.requireLoginId(httpRequest);
        postService.deletePost(id, loginMemberId);
    }
}