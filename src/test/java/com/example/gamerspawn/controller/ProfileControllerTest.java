package com.example.gamerspawn.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.MAP;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.gamerspawn.auth.TokenStore;
import com.example.gamerspawn.client.BackendApiClient;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

@ExtendWith(MockitoExtension.class)
class ProfileControllerTest {

    private static final String TOKEN = "valid-token";

    @Mock
    private BackendApiClient backendApiClient;

    @Mock
    private TokenStore tokenStore;

    @InjectMocks
    private ProfileController profileController;

    @Captor
    private ArgumentCaptor<Map<String, Object>> sentEvent;

    private final MockHttpSession session = new MockHttpSession();

    private final RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

    @BeforeEach
    void returnSessionToken() {
        when(tokenStore.requireToken(session)).thenReturn(TOKEN);
    }

    @Test
    @DisplayName("Should send only allowed fields trimmed and blank fields as null")
    void shouldSendOnlyAllowedFieldsTrimmedAndBlankFieldsAsNull() {
        Map<String, String> params = Map.of(
                "title", "  Game Jam Chile  ",
                "description", "   ",
                "id", "99",
                "createdBy", "admin",
                "organizer", "Indie Devs Chile");

        String view = profileController.createEvent(params, session, redirectAttributes);

        verify(backendApiClient).createEvent(sentEvent.capture(), eq(TOKEN));
        assertThat(sentEvent.getValue())
                .containsEntry("title", "Game Jam Chile")
                .containsEntry("organizer", "Indie Devs Chile")
                .containsEntry("description", null)
                .doesNotContainKeys("id", "createdBy");
        assertThat(view).isEqualTo("redirect:/profile");
        assertThat(redirectAttributes.getFlashAttributes()).asInstanceOf(MAP).containsEntry("profileMessage", "Evento creado.");
    }

    @Test
    @DisplayName("Should keep the form values when the event cannot be created")
    void shouldKeepTheFormValuesWhenTheEventCannotBeCreated() {
        when(backendApiClient.createEvent(anyMap(), eq(TOKEN)))
                .thenThrow(HttpClientErrorException.create(HttpStatus.BAD_REQUEST, "Bad Request", null, null, null));

        String view = profileController.createEvent(Map.of("title", " Game Jam "), session, redirectAttributes);

        assertThat(view).isEqualTo("redirect:/profile");
        assertThat(redirectAttributes.getFlashAttributes()).asInstanceOf(MAP).containsKey("profileError");
        assertThat(redirectAttributes.getFlashAttributes().get("eventForm"))
                .asInstanceOf(MAP)
                .containsEntry("title", "Game Jam");
    }
}
