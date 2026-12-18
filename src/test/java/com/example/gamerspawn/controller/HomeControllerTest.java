package com.example.gamerspawn.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.example.gamerspawn.client.BackendApiClient;
import com.example.gamerspawn.model.EventView;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.ui.ConcurrentModel;

@ExtendWith(MockitoExtension.class)
class HomeControllerTest {

    @Mock
    private BackendApiClient backendApiClient;

    @InjectMocks
    private HomeController homeController;

    private final ConcurrentModel model = new ConcurrentModel();

    private final List<EventView> events = List.of(new EventView());

    @BeforeEach
    void returnPublicEvents() {
        when(backendApiClient.getEvents()).thenReturn(events);
    }

    @Test
    @DisplayName("Should show events and the username of an authenticated user")
    void shouldShowEventsAndTheUsernameOfAnAuthenticatedUser() {
        var user1 = UsernamePasswordAuthenticationToken.authenticated(
                "user1", null, List.of(new SimpleGrantedAuthority("ROLE_USER")));

        String view = homeController.home(user1, model);

        assertThat(view).isEqualTo("home");
        assertThat(model.getAttribute("events")).isSameAs(events);
        assertThat(model.getAttribute("username")).isEqualTo("user1");
    }

    @Test
    @DisplayName("Should show events without a username to an anonymous visitor")
    void shouldShowEventsWithoutAUsernameToAnAnonymousVisitor() {
        var anonymous = new AnonymousAuthenticationToken(
                "key", "anonymousUser", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS")));

        String view = homeController.home(anonymous, model);

        assertThat(view).isEqualTo("home");
        assertThat(model.getAttribute("events")).isSameAs(events);
        assertThat(model.containsAttribute("username")).isFalse();
    }

    @Test
    @DisplayName("Should show events without a username when there is no authentication")
    void shouldShowEventsWithoutAUsernameWhenThereIsNoAuthentication() {
        String view = homeController.home(null, model);

        assertThat(view).isEqualTo("home");
        assertThat(model.getAttribute("events")).isSameAs(events);
        assertThat(model.containsAttribute("username")).isFalse();
    }

    @Test
    @DisplayName("Should not show the username of an unauthenticated login attempt")
    void shouldNotShowTheUsernameOfAnUnauthenticatedLoginAttempt() {
        var attempt = UsernamePasswordAuthenticationToken.unauthenticated("user1", "wrong-password");

        homeController.home(attempt, model);

        assertThat(model.containsAttribute("username")).isFalse();
    }
}
