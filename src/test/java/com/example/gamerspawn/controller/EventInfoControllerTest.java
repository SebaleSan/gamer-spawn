package com.example.gamerspawn.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.example.gamerspawn.auth.TokenStore;
import com.example.gamerspawn.client.BackendApiClient;
import com.example.gamerspawn.model.CommentView;
import com.example.gamerspawn.model.EventView;
import com.example.gamerspawn.model.RatingView;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.ui.ConcurrentModel;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class EventInfoControllerTest {

    private static final Long EVENT_ID = 1L;
    private static final String TOKEN = "valid-token";
    private static final String PUBLIC_URL = "http://localhost:8080";

    @Mock
    private BackendApiClient backendApiClient;

    @Mock
    private TokenStore tokenStore;

    private EventInfoController eventInfoController;

    private final MockHttpSession session = new MockHttpSession();

    private final ConcurrentModel model = new ConcurrentModel();

    @BeforeEach
    void createController() {
        eventInfoController = new EventInfoController(backendApiClient, tokenStore, PUBLIC_URL);
        when(tokenStore.requireToken(session)).thenReturn(TOKEN);
    }

    @Test
    @DisplayName("Should show event with comments, rating, admin flag and share url")
    void shouldShowEventWithCommentsRatingAdminFlagAndShareUrl() {
        EventView event = new EventView();
        List<CommentView> comments = List.of(new CommentView());
        RatingView rating = new RatingView();
        when(backendApiClient.getEventById(EVENT_ID, TOKEN)).thenReturn(event);
        when(backendApiClient.getComments(EVENT_ID, TOKEN)).thenReturn(comments);
        when(backendApiClient.getRating(EVENT_ID, TOKEN)).thenReturn(rating);
        when(backendApiClient.getMedia(EVENT_ID, TOKEN)).thenReturn(List.of());

        String view = eventInfoController.eventInfoById(EVENT_ID, session, userWithRole("admin", "ROLE_ADMIN"), model);

        assertThat(view).isEqualTo("event-info");
        assertThat(model.getAttribute("event")).isSameAs(event);
        assertThat(model.getAttribute("comments")).isSameAs(comments);
        assertThat(model.getAttribute("rating")).isSameAs(rating);
        assertThat(model.getAttribute("currentUsername")).isEqualTo("admin");
        assertThat(model.getAttribute("isAdmin")).isEqualTo(true);
        assertThat(model.getAttribute("shareUrl")).isEqualTo("http://localhost:8080/event-info/1");
    }

    @Test
    @DisplayName("Should not mark a regular user as admin")
    void shouldNotMarkARegularUserAsAdmin() {
        when(backendApiClient.getEventById(EVENT_ID, TOKEN)).thenReturn(new EventView());

        eventInfoController.eventInfoById(EVENT_ID, session, userWithRole("user1", "ROLE_USER"), model);

        assertThat(model.getAttribute("isAdmin")).isEqualTo(false);
    }

    @Test
    @DisplayName("Should return not found when the event does not exist")
    void shouldReturnNotFoundWhenTheEventDoesNotExist() {
        when(backendApiClient.getEventById(EVENT_ID, TOKEN))
                .thenThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", null, null, null));

        assertThatThrownBy(() -> eventInfoController.eventInfoById(
                EVENT_ID, session, userWithRole("user1", "ROLE_USER"), model))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    @DisplayName("Should still show the event when comments cannot be loaded")
    void shouldStillShowTheEventWhenCommentsCannotBeLoaded() {
        EventView event = new EventView();
        when(backendApiClient.getEventById(EVENT_ID, TOKEN)).thenReturn(event);
        when(backendApiClient.getComments(EVENT_ID, TOKEN)).thenThrow(new ResourceAccessException("Backend down"));

        String view = eventInfoController.eventInfoById(EVENT_ID, session, userWithRole("user1", "ROLE_USER"), model);

        assertThat(view).isEqualTo("event-info");
        assertThat(model.getAttribute("event")).isSameAs(event);
        assertThat(model.getAttribute("comments")).isEqualTo(List.of());
        assertThat(model.getAttribute("feedbackError"))
                .isEqualTo("No se pudieron cargar los comentarios y valoraciones.");
    }

    private Authentication userWithRole(String username, String role) {
        return UsernamePasswordAuthenticationToken.authenticated(
                username, null, List.of(new SimpleGrantedAuthority(role)));
    }

    @Test
    @DisplayName("Should list private events using the session token")
    void shouldListPrivateEventsUsingTheSessionToken() {
        List<EventView> events = List.of(new EventView());
        when(backendApiClient.getPrivateEvents(TOKEN)).thenReturn(events);

        String view = eventInfoController.eventInfo(session, model);

        assertThat(view).isEqualTo("event-info");
        assertThat(model.getAttribute("events")).isSameAs(events);
    }

    @Test
    @DisplayName("Should still show the event and its comments when media cannot be loaded")
    void shouldStillShowTheEventAndItsCommentsWhenMediaCannotBeLoaded() {
        EventView event = new EventView();
        List<CommentView> comments = List.of(new CommentView());
        when(backendApiClient.getEventById(EVENT_ID, TOKEN)).thenReturn(event);
        when(backendApiClient.getComments(EVENT_ID, TOKEN)).thenReturn(comments);
        when(backendApiClient.getMedia(EVENT_ID, TOKEN)).thenThrow(new ResourceAccessException("Backend down"));

        String view = eventInfoController.eventInfoById(EVENT_ID, session, userWithRole("user1", "ROLE_USER"), model);

        assertThat(view).isEqualTo("event-info");
        assertThat(model.getAttribute("event")).isSameAs(event);
        assertThat(model.getAttribute("comments")).isSameAs(comments);
        assertThat(model.getAttribute("mediaItems")).isEqualTo(List.of());
        assertThat(model.getAttribute("mediaError")).isEqualTo("No se pudieron cargar las fotos y videos.");
        assertThat(model.containsAttribute("feedbackError")).isFalse();
    }
}
