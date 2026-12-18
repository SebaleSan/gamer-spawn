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
class EventRatingControllerTest {

    private static final Long EVENT_ID = 1L;
    private static final String TOKEN = "valid-token";

    @Mock
    private BackendApiClient backendApiClient;

    @Mock
    private TokenStore tokenStore;

    @InjectMocks
    private EventRatingController eventRatingController;

    private final MockHttpSession session = new MockHttpSession();

    private final RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

    @BeforeEach
    void returnSessionToken() {
        when(tokenStore.requireToken(session)).thenReturn(TOKEN);
    }

    @Test
    @DisplayName("Should save rating and return to the event page without errors")
    void shouldSaveRatingAndReturnToTheEventPageWithoutErrors() {
        String view = eventRatingController.saveRating(EVENT_ID, 5, session, redirectAttributes);

        verify(backendApiClient).saveRating(EVENT_ID, 5, TOKEN);
        assertThat(view).isEqualTo("redirect:/event-info/{id}");
        assertThat(redirectAttributes.getFlashAttributes()).asInstanceOf(MAP).isEmpty();
    }

    @Test
    @DisplayName("Should show an error message when the backend rejects the score")
    void shouldShowAnErrorMessageWhenTheBackendRejectsTheScore() {
        when(backendApiClient.saveRating(EVENT_ID, 9, TOKEN))
                .thenThrow(HttpClientErrorException.create(HttpStatus.BAD_REQUEST, "Bad Request", null, null, null));

        String view = eventRatingController.saveRating(EVENT_ID, 9, session, redirectAttributes);

        assertThat(view).isEqualTo("redirect:/event-info/{id}");
        assertThat(redirectAttributes.getFlashAttributes()).asInstanceOf(MAP)
                .containsEntry("ratingError", "No se pudo guardar la valoración.");
    }

    @Test
    @DisplayName("Should delete rating and return to the event page without errors")
    void shouldDeleteRatingAndReturnToTheEventPageWithoutErrors() {
        String view = eventRatingController.deleteRating(EVENT_ID, session, redirectAttributes);

        verify(backendApiClient).deleteRating(EVENT_ID, TOKEN);
        assertThat(view).isEqualTo("redirect:/event-info/{id}");
        assertThat(redirectAttributes.getFlashAttributes()).isEmpty();
    }

    @Test
    @DisplayName("Should show an error message when there is no rating to delete")
    void shouldShowAnErrorMessageWhenThereIsNoRatingToDelete() {
        doThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", null, null, null))
                .when(backendApiClient).deleteRating(EVENT_ID, TOKEN);

        String view = eventRatingController.deleteRating(EVENT_ID, session, redirectAttributes);

        assertThat(view).isEqualTo("redirect:/event-info/{id}");
        assertThat(redirectAttributes.getFlashAttributes()).asInstanceOf(MAP)
                .containsEntry("ratingError", "No se pudo eliminar la valoración.");
    }
}
