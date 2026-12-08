package com.example.gamerspawn.controller;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class LoginControllerTest {

    @Test
    @DisplayName("Should return the login view")
    void shouldReturnTheLoginView() {
        assertThat(new LoginController().login()).isEqualTo("login");
    }
}
