package com.example.gamerspawn.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.MAP;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.gamerspawn.auth.TokenStore;
import com.example.gamerspawn.client.BackendApiClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

@ExtendWith(MockitoExtension.class)
class EventMediaControllerTest {

    private static final Long EVENT_ID = 1L;
    private static final String TOKEN = "valid-token";

    @Mock
    private BackendApiClient backendApiClient;

    @Mock
    private TokenStore tokenStore;

    @InjectMocks
    private EventMediaController eventMediaController;

    private final MockHttpSession session = new MockHttpSession();

    private final RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

    @BeforeEach
    void returnSessionToken() {
        when(tokenStore.requireToken(session)).thenReturn(TOKEN);
    }

    @Test
    @DisplayName("Should add media and show a success message")
    void shouldAddMediaAndShowASuccessMessage() {
        String url = "https://example.com/photo.jpg";

        String view = eventMediaController.addMedia(EVENT_ID, "PHOTO", url, session, redirectAttributes);

        verify(backendApiClient).addMedia(EVENT_ID, "PHOTO", url, TOKEN);
        assertThat(view).isEqualTo("redirect:/event-info/{id}#media");
        assertThat(redirectAttributes.getFlashAttributes()).asInstanceOf(MAP).containsEntry("mediaMessage", "Contenido agregado.");
    }

    @Test
    @DisplayName("Should show an error message when the backend rejects an unsafe url")
    void shouldShowAnErrorMessageWhenTheBackendRejectsAnUnsafeUrl() {
        String unsafeUrl = "javascript:alert(1)";
        when(backendApiClient.addMedia(EVENT_ID, "PHOTO", unsafeUrl, TOKEN))
                .thenThrow(HttpClientErrorException.create(HttpStatus.BAD_REQUEST, "Bad Request", null, null, null));

        String view = eventMediaController.addMedia(EVENT_ID, "PHOTO", unsafeUrl, session, redirectAttributes);

        assertThat(view).isEqualTo("redirect:/event-info/{id}#media");
        assertThat(redirectAttributes.getFlashAttributes()).asInstanceOf(MAP)
                .containsEntry("mediaError", "No se pudo agregar el contenido. Usa una URL https:// o un enlace de YouTube.")
                .doesNotContainKey("mediaMessage");
    }

    @Test
    @DisplayName("Should delete media and show a success message")
    void shouldDeleteMediaAndShowASuccessMessage() {
        String view = eventMediaController.deleteMedia(EVENT_ID, 7L, session, redirectAttributes);

        verify(backendApiClient).deleteMedia(EVENT_ID, 7L, TOKEN);
        assertThat(view).isEqualTo("redirect:/event-info/{id}#media");
        assertThat(redirectAttributes.getFlashAttributes()).asInstanceOf(MAP)
                .containsEntry("mediaMessage", "Contenido eliminado.")
                .doesNotContainKey("mediaError");
    }

    @Test
    @DisplayName("Should show an error message when the backend refuses to delete the media")
    void shouldShowAnErrorMessageWhenTheBackendRefusesToDeleteTheMedia() {
        doThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", null, null, null))
                .when(backendApiClient).deleteMedia(EVENT_ID, 7L, TOKEN);

        String view = eventMediaController.deleteMedia(EVENT_ID, 7L, session, redirectAttributes);

        assertThat(view).isEqualTo("redirect:/event-info/{id}#media");
        assertThat(redirectAttributes.getFlashAttributes()).asInstanceOf(MAP)
                .containsEntry("mediaError", "No se pudo eliminar el contenido.")
                .doesNotContainKey("mediaMessage");
    }
}
