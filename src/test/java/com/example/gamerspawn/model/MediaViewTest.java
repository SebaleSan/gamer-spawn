package com.example.gamerspawn.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class MediaViewTest {

    @Test
    @DisplayName("Should read media sent by the backend, including media without an uploader")
    void shouldReadMediaSentByTheBackendIncludingMediaWithoutAnUploader() {
        String json = """
                {
                  "id": 5,
                  "type": "VIDEO",
                  "url": "https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ",
                  "username": null,
                  "createdAt": "2026-12-01T10:00:00"
                }
                """;

        MediaView media = JsonMapper.builder().build().readValue(json, MediaView.class);

        assertThat(media.getId()).isEqualTo(5L);
        assertThat(media.getType()).isEqualTo("VIDEO");
        assertThat(media.getUrl()).isEqualTo("https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ");
        assertThat(media.getUsername()).isNull();
        assertThat(media.getCreatedAt()).isEqualTo(LocalDateTime.of(2026, 12, 1, 10, 0));
    }
}
