package com.example.gamerspawn.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CommentViewTest {

    @Test
    @DisplayName("Should keep the comment data received from the backend")
    void shouldKeepTheCommentDataReceivedFromTheBackend() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 1, 10, 0);
        LocalDateTime updatedAt = createdAt.plusMinutes(5);
        CommentView comment = new CommentView();

        comment.setId(10L);
        comment.setUsername("user1");
        comment.setContent("Great event");
        comment.setCreatedAt(createdAt);
        comment.setUpdatedAt(updatedAt);

        assertThat(comment.getId()).isEqualTo(10L);
        assertThat(comment.getUsername()).isEqualTo("user1");
        assertThat(comment.getContent()).isEqualTo("Great event");
        assertThat(comment.getCreatedAt()).isEqualTo(createdAt);
        assertThat(comment.getUpdatedAt()).isEqualTo(updatedAt);
    }
}
