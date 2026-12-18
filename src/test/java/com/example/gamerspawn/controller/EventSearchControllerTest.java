package com.example.gamerspawn.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.gamerspawn.client.BackendApiClient;
import com.example.gamerspawn.model.EventView;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ConcurrentModel;
import org.springframework.web.client.ResourceAccessException;

@ExtendWith(MockitoExtension.class)
class EventSearchControllerTest {

    @Mock
    private BackendApiClient backendApiClient;

    @InjectMocks
    private EventSearchController eventSearchController;

    @Captor
    private ArgumentCaptor<Map<String, String>> sentFilters;

    private final ConcurrentModel model = new ConcurrentModel();

    @Test
    @DisplayName("Should trim filters and cut values longer than 100 characters")
    void shouldTrimFiltersAndCutValuesLongerThan100Characters() {
        List<EventView> events = List.of(new EventView());
        when(backendApiClient.searchEvents(anyMap())).thenReturn(events);

        String view = search("  Game Jam  ", "x".repeat(150), "2026-12-13");

        verify(backendApiClient).searchEvents(sentFilters.capture());
        assertThat(sentFilters.getValue())
                .containsEntry("title", "Game Jam")
                .containsEntry("city", "x".repeat(100))
                .containsEntry("eventDate", "2026-12-13");
        assertThat(view).isEqualTo("events");
        assertThat(model.getAttribute("events")).isSameAs(events);
        assertThat(model.getAttribute("errorMessage")).isNull();
    }

    @Test
    @DisplayName("Should ignore an invalid date and show a warning")
    void shouldIgnoreAnInvalidDateAndShowAWarning() {
        when(backendApiClient.searchEvents(anyMap())).thenReturn(List.of());

        search("", "", "13-12-2026");

        verify(backendApiClient).searchEvents(sentFilters.capture());
        assertThat(sentFilters.getValue()).containsEntry("eventDate", "");
        assertThat(model.getAttribute("errorMessage"))
                .isEqualTo("La fecha ingresada no es válida. Se muestran los eventos sin filtrar por fecha.");
    }

    @Test
    @DisplayName("Should show an empty list when the backend is unavailable")
    void shouldShowAnEmptyListWhenTheBackendIsUnavailable() {
        when(backendApiClient.searchEvents(anyMap())).thenThrow(new ResourceAccessException("Backend down"));

        String view = search("", "", "");

        assertThat(view).isEqualTo("events");
        assertThat(model.getAttribute("events")).isEqualTo(List.of());
        assertThat(model.getAttribute("errorMessage"))
                .isEqualTo("No fue posible consultar los eventos en este momento. Intenta nuevamente más tarde.");
    }

    private String search(String title, String city, String eventDate) {
        return eventSearchController.searchEvents(title, "", "", "", "", city, "", eventDate, model);
    }

    @Test
    @DisplayName("Should treat missing filters as empty values")
    void shouldTreatMissingFiltersAsEmptyValues() {
        when(backendApiClient.searchEvents(anyMap())).thenReturn(List.of());

        eventSearchController.searchEvents(null, null, null, null, null, null, null, null, model);

        verify(backendApiClient).searchEvents(sentFilters.capture());
        assertThat(sentFilters.getValue()).hasSize(8).allSatisfy((key, value) -> assertThat(value).isEmpty());
        assertThat(model.getAttribute("errorMessage")).isNull();
    }
}
