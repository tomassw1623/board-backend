package com.example.board_backend.mapper;

import com.example.board_backend.dto.Post;
import com.example.board_backend.dto.request.PostFilter;
import com.example.board_backend.dto.response.PostSummary;
import java.util.List;
import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PostMapper {
    List<PostSummary> findAll(@Param("filter") PostFilter filter, @Param("size") int size, @Param("offset") int offset);
    int countPosts(@Param("filter") PostFilter filter);
    Optional<byte[]> image(Long id);
    boolean liked(@Param("id") Long id, @Param("memberId") Long memberId);
    void like(@Param("id") Long id, @Param("memberId") Long memberId);
    void unlike(@Param("id") Long id, @Param("memberId") Long memberId);
    Post findById(Long id);
    void insertPost(Post post);
    int updatePost(Post post);
    void deleteComments(Long id);
    int deletePost(Long id);
    int increaseViews(Long id);
}