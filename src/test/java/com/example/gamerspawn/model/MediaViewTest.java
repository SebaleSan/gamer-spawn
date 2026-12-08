package com.example.gamerspawn.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MediaViewTest {

    @Test
    @DisplayName("Should keep the media data received from the backend")
    void shouldKeepTheMediaDataReceivedFromTheBackend() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 1, 10, 0);
        MediaView media = new MediaView();

        media.setId(5L);
        media.setType("VIDEO");
        media.setUrl("https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ");
        media.setUsername("user1");
        media.setCreatedAt(createdAt);

        assertThat(media.getId()).isEqualTo(5L);
        assertThat(media.getType()).isEqualTo("VIDEO");
        assertThat(media.getUrl()).isEqualTo("https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ");
        assertThat(media.getUsername()).isEqualTo("user1");
        assertThat(media.getCreatedAt()).isEqualTo(createdAt);
    }
}
