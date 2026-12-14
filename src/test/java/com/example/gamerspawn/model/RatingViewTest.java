package com.example.gamerspawn.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class RatingViewTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    @DisplayName("Should read the rating summary with the user's own score")
    void shouldReadTheRatingSummaryWithTheUsersOwnScore() {
        RatingView rating = jsonMapper.readValue(
                "{\"averageScore\":4.5,\"totalRatings\":2,\"myScore\":5}", RatingView.class);

        assertThat(rating.getAverageScore()).isEqualTo(4.5);
        assertThat(rating.getTotalRatings()).isEqualTo(2L);
        assertThat(rating.getMyScore()).isEqualTo(5);
    }

    @Test
    @DisplayName("Should read an event without ratings as no average and no personal score")
    void shouldReadAnEventWithoutRatingsAsNoAverageAndNoPersonalScore() {
        RatingView rating = jsonMapper.readValue(
                "{\"averageScore\":null,\"totalRatings\":0,\"myScore\":null}", RatingView.class);

        assertThat(rating.getAverageScore()).isNull();
        assertThat(rating.getTotalRatings()).isZero();
        assertThat(rating.getMyScore()).isNull();
    }
}
