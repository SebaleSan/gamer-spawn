package com.example.gamerspawn.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RatingViewTest {

    @Test
    @DisplayName("Should keep the rating summary received from the backend")
    void shouldKeepTheRatingSummaryReceivedFromTheBackend() {
        RatingView rating = new RatingView();

        rating.setAverageScore(4.5);
        rating.setTotalRatings(2L);
        rating.setMyScore(4);

        assertThat(rating.getAverageScore()).isEqualTo(4.5);
        assertThat(rating.getTotalRatings()).isEqualTo(2L);
        assertThat(rating.getMyScore()).isEqualTo(4);
    }
}
