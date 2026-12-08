package com.example.gamerspawn.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.MAP;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.gamerspawn.auth.TokenStore;
import com.example.gamerspawn.client.BackendApiClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

@ExtendWith(MockitoExtension.class)
class EventCommentControllerTest {

    private static final Long EVENT_ID = 1L;

    @Mock
    private BackendApiClient backendApiClient;

    @Mock
    private TokenStore tokenStore;

    @InjectMocks
    private EventCommentController eventCommentController;

    private final MockHttpSession session = new MockHttpSession();

    private final RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

    @Test
    @DisplayName("Should publish comment and show a success message")
    void shouldPublishCommentAndShowASuccessMessage() {
        when(tokenStore.requireToken(session)).thenReturn("valid-token");

        String view = eventCommentController.createComment(EVENT_ID, "Great event", session, redirectAttributes);

        verify(backendApiClient).createComment(EVENT_ID, "Great event", "valid-token");
        assertThat(view).isEqualTo("redirect:/event-info/{id}#comments");
        assertThat(redirectAttributes.getFlashAttributes()).asInstanceOf(MAP)
                .containsEntry("feedbackMessage", "Comentario publicado.")
                .doesNotContainKey("feedbackError");
    }

    @Test
    @DisplayName("Should show an error message when the backend rejects the comment")
    void shouldShowAnErrorMessageWhenTheBackendRejectsTheComment() {
        when(tokenStore.requireToken(session)).thenReturn("valid-token");
        when(backendApiClient.createComment(EVENT_ID, " ", "valid-token"))
                .thenThrow(HttpClientErrorException.create(HttpStatus.BAD_REQUEST, "Bad Request", null, null, null));

        String view = eventCommentController.createComment(EVENT_ID, " ", session, redirectAttributes);

        assertThat(view).isEqualTo("redirect:/event-info/{id}#comments");
        assertThat(redirectAttributes.getFlashAttributes()).asInstanceOf(MAP)
                .containsEntry("feedbackError", "No se pudo publicar el comentario.")
                .doesNotContainKey("feedbackMessage");
    }

    @Test
    @DisplayName("Should not call the backend when the session has no token")
    void shouldNotCallTheBackendWhenTheSessionHasNoToken() {
        when(tokenStore.requireToken(session)).thenThrow(new AuthenticationCredentialsNotFoundException("No token"));

        eventCommentController.createComment(EVENT_ID, "Great event", session, redirectAttributes);

        verifyNoInteractions(backendApiClient);
        assertThat(redirectAttributes.getFlashAttributes()).asInstanceOf(MAP).containsKey("feedbackError");
    }
}
