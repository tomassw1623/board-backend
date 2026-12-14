package com.example.board_backend.service;

import com.example.board_backend.dto.Comment;
import com.example.board_backend.dto.Member;
import com.example.board_backend.dto.request.CommentCreateRequest;
import com.example.board_backend.exception.ForbiddenException;
import com.example.board_backend.exception.InvalidInputException;
import com.example.board_backend.exception.NotFoundException;
import com.example.board_backend.mapper.CommentMapper;
import com.example.board_backend.mapper.PostMapper;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class CommentService {

    private final CommentMapper commentMapper;
    private final PostMapper postMapper;

    public CommentService(CommentMapper commentMapper, PostMapper postMapper) {
        this.commentMapper = commentMapper;
        this.postMapper = postMapper;
    }

    public List<Comment> getCommentsByPostId(Long postId) {
        validatePostExists(postId);
        return commentMapper.findByPostId(postId);
    }

    public void addComment(Long postId, Member member, CommentCreateRequest request) {
        validatePostExists(postId);
        if (request.parentId() != null) {
            Comment parent = commentMapper.findById(request.parentId());
            if (parent == null || !postId.equals(parent.getPostId()) || parent.getParentId() != null) {
                throw new InvalidInputException("같은 게시글의 원댓글에만 답글을 달 수 있습니다.");
            }
        }
        Comment comment = new Comment();
        comment.setParentId(request.parentId());
        comment.setPostId(postId);
        comment.setMemberId(member.getId());
        comment.setAuthor(member.getNickname());
        comment.setContent(request.content());
        commentMapper.insert(comment);
    }

    public void deleteComment(Long id, Long loginMemberId) {
        owned(id, loginMemberId);
        commentMapper.delete(id);
    }

    public List<Comment> mine(Long memberId) {
        return commentMapper.mine(memberId);
    }

    public void edit(Long id, Long memberId, String content) {
        Comment comment = owned(id, memberId);
        comment.setContent(content);
        if (commentMapper.edit(comment) == 0) throw new NotFoundException("삭제된 댓글입니다.");
    }

    private Comment owned(Long id, Long loginMemberId) {
        Comment comment = commentMapper.findById(id);
        if (comment == null) {
            throw new NotFoundException("댓글을 찾을 수 없습니다. id=" + id);
        }
        if (!Objects.equals(comment.getMemberId(), loginMemberId)) {
            throw new ForbiddenException("본인이 작성한 댓글만 수정 또는 삭제할 수 있습니다.");
        }
        return comment;
    }

    private void validatePostExists(Long postId) {
        if (postMapper.findById(postId) == null) {
            throw new NotFoundException("게시글을 찾을 수 없습니다. id=" + postId);
        }
    }
}