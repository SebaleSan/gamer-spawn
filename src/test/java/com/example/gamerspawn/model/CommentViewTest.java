package com.example.gamerspawn.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class CommentViewTest {

    @Test
    @DisplayName("Should read a comment sent by the backend with its author and dates")
    void shouldReadACommentSentByTheBackendWithItsAuthorAndDates() {
        String json = """
                {
                  "id": 10,
                  "username": "user1",
                  "content": "Great event",
                  "createdAt": "2026-12-01T10:00:00",
                  "updatedAt": "2026-12-01T10:05:00"
                }
                """;

        CommentView comment = JsonMapper.builder().build().readValue(json, CommentView.class);

        assertThat(comment.getId()).isEqualTo(10L);
        assertThat(comment.getUsername()).isEqualTo("user1");
        assertThat(comment.getContent()).isEqualTo("Great event");
        assertThat(comment.getCreatedAt()).isEqualTo(LocalDateTime.of(2026, 12, 1, 10, 0));
        assertThat(comment.getUpdatedAt()).isEqualTo(LocalDateTime.of(2026, 12, 1, 10, 5));
    }
}
