package com.example.gamerspawn.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;

class TokenStoreTest {

    private final TokenStore tokenStore = new TokenStore();

    private final MockHttpSession session = new MockHttpSession();

    @Test
    @DisplayName("Should return token saved in the session")
    void shouldReturnTokenSavedInTheSession() {
        tokenStore.save(session, "valid-token");

        assertThat(tokenStore.requireToken(session)).isEqualTo("valid-token");
    }

    @Test
    @DisplayName("Should not return token when the session has none")
    void shouldNotReturnTokenWhenTheSessionHasNone() {
        assertThatThrownBy(() -> tokenStore.requireToken(session))
                .isInstanceOf(AuthenticationCredentialsNotFoundException.class);
    }

    @Test
    @DisplayName("Should not return token when the saved token is blank")
    void shouldNotReturnTokenWhenTheSavedTokenIsBlank() {
        tokenStore.save(session, "   ");

        assertThatThrownBy(() -> tokenStore.requireToken(session))
                .isInstanceOf(AuthenticationCredentialsNotFoundException.class);
    }
}
