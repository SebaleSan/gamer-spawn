package com.example.gamerspawn.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class EventViewTest {

    private static final String BACKEND_EVENT_JSON = """
            {
              "id": 3,
              "title": "Game Jam Chile",
              "eventDate": "2026-12-13",
              "eventTime": "09:00:00",
              "location": "Online",
              "accessLink": "https://meet.example.com/game-jam-chile",
              "eventType": "Game jam",
              "videoGame": "Unity",
              "category": "Desarrollo",
              "country": "Chile",
              "city": "Online",
              "modality": "ONLINE",
              "description": "Desafío de desarrollo de videojuegos.",
              "organizer": "Indie Devs Chile",
              "participationRequirements": "Equipo de 2 a 5 personas.",
              "registrationInformation": "Registro gratuito.",
              "imageUrl": "/images/events/300-nodonueve-imagen.webp"
            }
            """;

    @Test
    @DisplayName("Should read every field of an event sent by the backend")
    void shouldReadEveryFieldOfAnEventSentByTheBackend() {
        EventView event = JsonMapper.builder().build().readValue(BACKEND_EVENT_JSON, EventView.class);

        assertThat(event.getId()).isEqualTo(3L);
        assertThat(event.getTitle()).isEqualTo("Game Jam Chile");
        assertThat(event.getEventDate()).isEqualTo("2026-12-13");
        assertThat(event.getEventTime()).isEqualTo("09:00:00");
        assertThat(event.getLocation()).isEqualTo("Online");
        assertThat(event.getAccessLink()).isEqualTo("https://meet.example.com/game-jam-chile");
        assertThat(event.getEventType()).isEqualTo("Game jam");
        assertThat(event.getVideoGame()).isEqualTo("Unity");
        assertThat(event.getCategory()).isEqualTo("Desarrollo");
        assertThat(event.getCountry()).isEqualTo("Chile");
        assertThat(event.getCity()).isEqualTo("Online");
        assertThat(event.getModality()).isEqualTo("ONLINE");
        assertThat(event.getDescription()).isEqualTo("Desafío de desarrollo de videojuegos.");
        assertThat(event.getOrganizer()).isEqualTo("Indie Devs Chile");
        assertThat(event.getParticipationRequirements()).isEqualTo("Equipo de 2 a 5 personas.");
        assertThat(event.getRegistrationInformation()).isEqualTo("Registro gratuito.");
        assertThat(event.getImageUrl()).isEqualTo("/images/events/300-nodonueve-imagen.webp");
    }

    @Test
    @DisplayName("Should leave optional fields empty when the backend does not send them")
    void shouldLeaveOptionalFieldsEmptyWhenTheBackendDoesNotSendThem() {
        EventView event = JsonMapper.builder().build()
                .readValue("{\"id\":1,\"title\":\"LAN Party\",\"accessLink\":null}", EventView.class);

        assertThat(event.getTitle()).isEqualTo("LAN Party");
        assertThat(event.getAccessLink()).isNull();
        assertThat(event.getImageUrl()).isNull();
    }
}
