package com.example.gamerspawn.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EventViewTest {

    @Test
    @DisplayName("Should keep the event data received from the backend")
    void shouldKeepTheEventDataReceivedFromTheBackend() {
        EventView event = new EventView();

        event.setId(3L);
        event.setTitle("Game Jam Chile");
        event.setEventDate("2026-12-13");
        event.setEventTime("09:00");
        event.setModality("ONLINE");
        event.setAccessLink("https://meet.example.com/game-jam-chile");
        event.setOrganizer("Indie Devs Chile");
        event.setImageUrl("/images/events/300-nodonueve-imagen.webp");

        assertThat(event.getId()).isEqualTo(3L);
        assertThat(event.getTitle()).isEqualTo("Game Jam Chile");
        assertThat(event.getEventDate()).isEqualTo("2026-12-13");
        assertThat(event.getEventTime()).isEqualTo("09:00");
        assertThat(event.getModality()).isEqualTo("ONLINE");
        assertThat(event.getAccessLink()).isEqualTo("https://meet.example.com/game-jam-chile");
        assertThat(event.getOrganizer()).isEqualTo("Indie Devs Chile");
        assertThat(event.getImageUrl()).isEqualTo("/images/events/300-nodonueve-imagen.webp");
    }
}
