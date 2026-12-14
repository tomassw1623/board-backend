package com.example.board_backend;

import com.example.board_backend.dto.request.*;
import com.example.board_backend.exception.ForbiddenException;
import com.example.board_backend.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
@EnabledIfEnvironmentVariable(named = "BOARD_DB_TEST", matches = "true")
class BoardBackandApplicationTests {
    @Autowired MemberService members;
    @Autowired PostService posts;
    @Autowired CommentService comments;

    @Test
    void boardWorkflow() {
        String username = "test" + System.nanoTime() % 1000000000;
        members.signup(new SignupRequest(username, "password123", "작성자"));
        var member = members.login(new LoginRequest(username, "password123"));
        Long user = member.getId();
        String image = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=";
        posts.createPost(member, new PostCreateRequest("테스트", "본문", "정보", image));
        var filter = new PostFilter("작성", "author", "popular", "정보", user);
        assertThat(posts.getTotalPages(filter, 10)).isOne();
        Long id = posts.getPosts(filter, 10, 0).get(0).id();
        assertThat(posts.image(id)).isNotEmpty();
        posts.setLike(id, user, true);
        posts.setLike(id, user, true);
        assertThat(posts.liked(id, user)).isTrue();
        assertThat(posts.detail(id).likeCount()).isOne();
        comments.addComment(id, member, new CommentCreateRequest("댓글"));
        Long parent = comments.mine(user).get(0).getId();
        assertThatThrownBy(() -> comments.edit(parent, user + 1, "수정")).isInstanceOf(ForbiddenException.class);
        comments.edit(parent, user, "수정");
        assertThat(comments.mine(user).get(0).getContent()).isEqualTo("수정");
        comments.addComment(id, member, new CommentCreateRequest("답글", parent));
        Long reply = comments.mine(user).get(0).getId();
        assertThatThrownBy(() -> comments.addComment(id, member, new CommentCreateRequest("중첩", reply)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(posts.getPosts(filter, 10, 0).get(0).commentCount()).isEqualTo(2);
        comments.deleteComment(parent, user);
        assertThat(comments.getCommentsByPostId(id).get(0).isDeleted()).isTrue();
        assertThat(posts.detail(id).commentCount()).isOne();
        posts.setLike(id, user, false);
        assertThat(posts.liked(id, user)).isFalse();
        posts.updatePost(id, user, new PostUpdateRequest("수정", "내용", "질문", null, true));
        assertThat(posts.detail(id).hasImage()).isFalse();
        members.updateProfile(user, new ProfileRequest("새이름", "password123", "password456"));
        assertThat(members.login(new LoginRequest(username, "password456")).getNickname()).isEqualTo("새이름");
        assertThat(posts.detail(id).author()).isEqualTo("새이름");
        assertThat(comments.mine(user).get(0).getAuthor()).isEqualTo("새이름");
        posts.deletePost(id, user);
        assertThat(comments.mine(user)).isEmpty();
    }
}
