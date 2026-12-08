package com.example.gamerspawn.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.gamerspawn.model.CommentView;
import com.example.gamerspawn.model.EventView;
import com.example.gamerspawn.model.RatingView;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;

class BackendApiClientTest {

    private static final String TOKEN = "valid-token";
    private static final String EVENTS_JSON = "[{\"id\":1,\"title\":\"Game Jam Chile\",\"city\":\"Online\"}]";
    private static final String EVENT_JSON = "{\"id\":1,\"title\":\"Game Jam Chile\"}";
    private static final String COMMENT_JSON = "{\"id\":10,\"username\":\"user1\",\"content\":\"Great event\"}";

    private final Map<String, FakeResponse> responses = new HashMap<>();

    private HttpServer fakeBackend;

    private ReceivedRequest receivedRequest;

    private BackendApiClient backendApiClient;

    @BeforeEach
    void startFakeBackend() throws IOException {
        fakeBackend = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        fakeBackend.createContext("/", exchange -> {
            receivedRequest = new ReceivedRequest(
                    exchange.getRequestMethod(),
                    exchange.getRequestURI().getPath(),
                    exchange.getRequestURI().getRawQuery(),
                    exchange.getRequestHeaders().getFirst("Authorization"),
                    new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            FakeResponse response = responses.getOrDefault(receivedRequest.path(), new FakeResponse(404, ""));
            byte[] body = response.body().getBytes(StandardCharsets.UTF_8);
            if (body.length > 0) {
                exchange.getResponseHeaders().add("Content-Type", "application/json");
            }
            exchange.sendResponseHeaders(response.status(), body.length > 0 ? body.length : -1);
            if (body.length > 0) {
                exchange.getResponseBody().write(body);
            }
            exchange.close();
        });
        fakeBackend.start();
        backendApiClient = new BackendApiClient("http://localhost:" + fakeBackend.getAddress().getPort());
    }

    @AfterEach
    void stopFakeBackend() {
        fakeBackend.stop(0);
    }

    @Test
    @DisplayName("Should send only non blank filters and return the events found")
    void shouldSendOnlyNonBlankFiltersAndReturnTheEventsFound() {
        respond("/api/events/search", 200, EVENTS_JSON);
        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("title", "");
        filters.put("city", "Online");
        filters.put("category", null);

        List<EventView> events = backendApiClient.searchEvents(filters);

        assertThat(receivedRequest.query()).isEqualTo("city=Online");
        assertThat(events).singleElement().satisfies(event -> {
            assertThat(event.getId()).isEqualTo(1L);
            assertThat(event.getTitle()).isEqualTo("Game Jam Chile");
        });
    }

    @Test
    @DisplayName("Should encode filter values so they cannot inject extra query parameters")
    void shouldEncodeFilterValuesSoTheyCannotInjectExtraQueryParameters() {
        respond("/api/events/search", 200, EVENTS_JSON);
        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("title", "jam&role=admin");

        backendApiClient.searchEvents(filters);

        assertThat(receivedRequest.query()).isEqualTo("title=jam%26role%3Dadmin");
    }

    @Test
    @DisplayName("Should return token when the backend accepts the credentials")
    void shouldReturnTokenWhenTheBackendAcceptsTheCredentials() {
        respond("/login", 200, TOKEN);

        String token = backendApiClient.authenticate("admin", "admin-password");

        assertThat(token).isEqualTo(TOKEN);
        assertThat(receivedRequest.method()).isEqualTo("POST");
        assertThat(receivedRequest.body()).contains("user=admin", "encryptedPass=admin-password");
    }

    @Test
    @DisplayName("Should not return token when the backend rejects the credentials")
    void shouldNotReturnTokenWhenTheBackendRejectsTheCredentials() {
        respond("/login", 401, "");

        assertThatThrownBy(() -> backendApiClient.authenticate("admin", "wrong-password"))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("Should not return token when the backend answers with an empty body")
    void shouldNotReturnTokenWhenTheBackendAnswersWithAnEmptyBody() {
        respond("/login", 200, "");

        assertThatThrownBy(() -> backendApiClient.authenticate("admin", "admin-password"))
                .isInstanceOf(AuthenticationServiceException.class);
    }

    @Test
    @DisplayName("Should not return token when the backend is unreachable")
    void shouldNotReturnTokenWhenTheBackendIsUnreachable() throws IOException {
        BackendApiClient clientWithoutBackend = new BackendApiClient("http://localhost:" + freePort());

        assertThatThrownBy(() -> clientWithoutBackend.authenticate("admin", "admin-password"))
                .isInstanceOf(AuthenticationServiceException.class);
    }

    @Test
    @DisplayName("Should send the new user as JSON when registering")
    void shouldSendTheNewUserAsJsonWhenRegistering() {
        respond("/register", 201, "");

        backendApiClient.register("newplayer", "newplayer@correo.cl", "Sup3rSecret!");

        assertThat(receivedRequest.method()).isEqualTo("POST");
        assertThat(receivedRequest.body()).contains(
                "\"username\":\"newplayer\"",
                "\"email\":\"newplayer@correo.cl\"",
                "\"password\":\"Sup3rSecret!\"");
    }

    @Test
    @DisplayName("Should return public events without sending a token")
    void shouldReturnPublicEventsWithoutSendingAToken() {
        respond("/api/events", 200, EVENTS_JSON);

        List<EventView> events = backendApiClient.getEvents();

        assertThat(events).hasSize(1);
        assertThat(receivedRequest.authorization()).isNull();
    }

    @Test
    @DisplayName("Should send the bearer token when requesting private events")
    void shouldSendTheBearerTokenWhenRequestingPrivateEvents() {
        respond("/api/private/events", 200, EVENTS_JSON);

        List<EventView> events = backendApiClient.getPrivateEvents(TOKEN);

        assertThat(events).hasSize(1);
        assertThat(receivedRequest.authorization()).isEqualTo("Bearer " + TOKEN);
    }

    @Test
    @DisplayName("Should send the bearer token when requesting the user's own events")
    void shouldSendTheBearerTokenWhenRequestingTheUsersOwnEvents() {
        respond("/api/private/events/mine", 200, EVENTS_JSON);

        List<EventView> events = backendApiClient.getMyEvents(TOKEN);

        assertThat(events).hasSize(1);
        assertThat(receivedRequest.authorization()).isEqualTo("Bearer " + TOKEN);
    }

    @Test
    @DisplayName("Should create event and return the saved event")
    void shouldCreateEventAndReturnTheSavedEvent() {
        respond("/api/private/events", 201, EVENT_JSON);

        EventView event = backendApiClient.createEvent(Map.of("title", "Game Jam Chile"), TOKEN);

        assertThat(event.getId()).isEqualTo(1L);
        assertThat(receivedRequest.method()).isEqualTo("POST");
        assertThat(receivedRequest.body()).contains("\"title\":\"Game Jam Chile\"");
        assertThat(receivedRequest.authorization()).isEqualTo("Bearer " + TOKEN);
    }

    @Test
    @DisplayName("Should return the event requested by id")
    void shouldReturnTheEventRequestedById() {
        respond("/api/private/events/1", 200, EVENT_JSON);

        EventView event = backendApiClient.getEventById(1L, TOKEN);

        assertThat(event.getTitle()).isEqualTo("Game Jam Chile");
    }

    @Test
    @DisplayName("Should return the comments of an event")
    void shouldReturnTheCommentsOfAnEvent() {
        respond("/api/private/events/1/comments", 200, "[" + COMMENT_JSON + "]");

        List<CommentView> comments = backendApiClient.getComments(1L, TOKEN);

        assertThat(comments).singleElement()
                .extracting(CommentView::getContent)
                .isEqualTo("Great event");
    }

    @Test
    @DisplayName("Should send the content when creating a comment")
    void shouldSendTheContentWhenCreatingAComment() {
        respond("/api/private/events/1/comments", 201, COMMENT_JSON);

        CommentView comment = backendApiClient.createComment(1L, "Great event", TOKEN);

        assertThat(comment.getId()).isEqualTo(10L);
        assertThat(receivedRequest.method()).isEqualTo("POST");
        assertThat(receivedRequest.body()).isEqualTo("{\"content\":\"Great event\"}");
    }

    @Test
    @DisplayName("Should use PUT when updating a comment")
    void shouldUsePutWhenUpdatingAComment() {
        respond("/api/private/events/1/comments/10", 200, COMMENT_JSON);

        backendApiClient.updateComment(1L, 10L, "Great event", TOKEN);

        assertThat(receivedRequest.method()).isEqualTo("PUT");
        assertThat(receivedRequest.authorization()).isEqualTo("Bearer " + TOKEN);
    }

    @Test
    @DisplayName("Should use DELETE when deleting a comment")
    void shouldUseDeleteWhenDeletingAComment() {
        respond("/api/private/events/1/comments/10", 204, "");

        backendApiClient.deleteComment(1L, 10L, TOKEN);

        assertThat(receivedRequest.method()).isEqualTo("DELETE");
        assertThat(receivedRequest.path()).isEqualTo("/api/private/events/1/comments/10");
    }

    @Test
    @DisplayName("Should send the score and return the updated rating")
    void shouldSendTheScoreAndReturnTheUpdatedRating() {
        respond("/api/private/events/1/rating", 200, "{\"averageScore\":4.5,\"totalRatings\":2,\"myScore\":5}");

        RatingView rating = backendApiClient.saveRating(1L, 5, TOKEN);

        assertThat(receivedRequest.method()).isEqualTo("PUT");
        assertThat(receivedRequest.body()).isEqualTo("{\"score\":5}");
        assertThat(rating.getAverageScore()).isEqualTo(4.5);
        assertThat(rating.getMyScore()).isEqualTo(5);
    }

    private void respond(String path, int status, String body) {
        responses.put(path, new FakeResponse(status, body));
    }

    private int freePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    private record FakeResponse(int status, String body) {
    }

    private record ReceivedRequest(String method, String path, String query, String authorization, String body) {
    }
}
