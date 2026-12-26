package com.flio.dto.comment;

import com.flio.entity.Comment;

import com.flio.entity.user.User;
import com.flio.entity.user.UserStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentResponse {
    private Long id;
    private String content;

    private Boolean isAnonymous;
    private int likeCount;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Long postId;
    private Long writerId;
    private String writerNickname;

    public CommentResponse(
            Long id,
            String content,
            Boolean isAnonymous,
            Long postId,
            Long writerId,
            String writerNickname,
            int likeCount,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.content = content;
        this.isAnonymous = isAnonymous;
        this.postId = postId;
        this.writerId = writerId;
        this.writerNickname = writerNickname;
        this.likeCount = likeCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }


    // 익명 글의 작성자 ID는 작성자 본인에게만 내려준다
    public static CommentResponse of(Comment comment, Long currentUserId) {
        User writer = comment.getWriter();
        String nickname;

        if (writer.getStatus() == UserStatus.DELETED) {
            nickname = "탈퇴한 사용자";
        } else if (comment.getIsAnonymous()) {
            nickname = "익명";
        } else {
            nickname = writer.getNickname();
        }

        Long writerId = writer.getId();
        if (comment.getIsAnonymous() && !writerId.equals(currentUserId)) {
            writerId = null;
        }

        return new CommentResponse(
                comment.getId(),
                comment.getContent(),
                comment.getIsAnonymous(),
                comment.getPost().getId(),
                writerId,
                nickname,
                comment.getLikeCount(),
                comment.getCreatedAt(),
                comment.getUpdatedAt()
        );
    }
}
