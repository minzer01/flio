package com.flio.dto.post;

import com.flio.entity.post.Post;
import com.flio.entity.post.Theme;
import com.flio.entity.post.Mood;
import com.flio.entity.user.User;
import com.flio.entity.user.UserStatus;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostResponse {
    private Long id;
    private String title;
    private String content;

    private String country;
    private List<Theme> themes;
    private Mood mood;

    private Boolean isAnonymous;
    private String imageUrl;
    private int likeCount;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Long writerId;
    private String writerNickname;

    public PostResponse(
            Long id,
            String title,
            String content,
            String country,
            List<Theme> themes,
            Mood mood,
            Boolean isAnonymous,
            String imageUrl,
            int likeCount,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            Long writerId,
            String writerNickname
    ) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.country = country;
        this.themes = themes;
        this.mood = mood;
        this.isAnonymous = isAnonymous;
        this.imageUrl = imageUrl;
        this.likeCount = likeCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.writerId = writerId;
        this.writerNickname = writerNickname;
    }
    // 익명 글의 작성자 ID는 작성자 본인에게만 내려준다
    public static PostResponse of(Post post, Long currentUserId) {
        User writer = post.getWriter();
        String nickname;

        if (writer.getStatus() == UserStatus.DELETED) {
            nickname = "탈퇴한 사용자";
        } else if (post.getIsAnonymous()) {
            nickname = "익명";
        } else {
            nickname = writer.getNickname();
        }

        Long writerId = writer.getId();
        if (post.getIsAnonymous() && !writerId.equals(currentUserId)) {
            writerId = null;
        }

        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getCountry(),
                post.getThemes(),
                post.getMood(),
                post.getIsAnonymous(),
                post.getImageUrl(),
                post.getLikeCount(),
                post.getCreatedAt(),
                post.getUpdatedAt(),
                writerId,
                nickname
        );
    }
}
