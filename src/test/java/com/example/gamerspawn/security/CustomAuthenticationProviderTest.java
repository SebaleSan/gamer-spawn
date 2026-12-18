package com.example.gamerspawn.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.gamerspawn.auth.TokenStore;
import com.example.gamerspawn.client.BackendApiClient;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@ExtendWith(MockitoExtension.class)
class CustomAuthenticationProviderTest {

    private static final String PASSWORD = "admin-password";

    @Mock
    private BackendApiClient backendApiClient;

    private final TokenStore tokenStore = new TokenStore();

    private final MockHttpServletRequest request = new MockHttpServletRequest();

    private CustomAuthenticationProvider authenticationProvider;

    @BeforeEach
    void bindRequestToCurrentThread() {
        authenticationProvider = new CustomAuthenticationProvider(backendApiClient, tokenStore);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void clearRequestFromCurrentThread() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("Should authenticate user with the roles from the token and save the token in the session")
    void shouldAuthenticateUserWithTheRolesFromTheTokenAndSaveTheTokenInTheSession() {
        String token = tokenWithPayload("{\"sub\":\"admin\",\"authorities\":[\"ROLE_ADMIN\"]}");
        when(backendApiClient.authenticate("admin", PASSWORD)).thenReturn(token);

        Authentication result = authenticationProvider.authenticate(loginAttempt("admin", PASSWORD));

        assertThat(result.isAuthenticated()).isTrue();
        assertThat(result.getName()).isEqualTo("admin");
        assertThat(result.getCredentials()).isNull();
        assertThat(result.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_ADMIN");
        assertThat(tokenStore.requireToken(request.getSession())).isEqualTo(token);
    }

    @Test
    @DisplayName("Should not authenticate when the username is blank")
    void shouldNotAuthenticateWhenTheUsernameIsBlank() {
        Authentication result = authenticationProvider.authenticate(loginAttempt(" ", PASSWORD));

        assertThat(result).isNull();
        verifyNoInteractions(backendApiClient);
    }

    @Test
    @DisplayName("Should not authenticate when the backend rejects the credentials")
    void shouldNotAuthenticateWhenTheBackendRejectsTheCredentials() {
        when(backendApiClient.authenticate("admin", "wrong-password"))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        assertThatThrownBy(() -> authenticationProvider.authenticate(loginAttempt("admin", "wrong-password")))
                .isInstanceOf(BadCredentialsException.class);
        assertThat(request.getSession(false)).isNull();
    }

    @Test
    @DisplayName("Should reject token without roles")
    void shouldRejectTokenWithoutRoles() {
        when(backendApiClient.authenticate("admin", PASSWORD))
                .thenReturn(tokenWithPayload("{\"sub\":\"admin\"}"));

        assertThatThrownBy(() -> authenticationProvider.authenticate(loginAttempt("admin", PASSWORD)))
                .isInstanceOf(AuthenticationServiceException.class);
    }

    @Test
    @DisplayName("Should not authenticate when the authentication has no username")
    void shouldNotAuthenticateWhenTheAuthenticationHasNoUsername() {
        Authentication withoutName = mock(Authentication.class);

        Authentication result = authenticationProvider.authenticate(withoutName);

        assertThat(result).isNull();
        verifyNoInteractions(backendApiClient);
    }

    @Test
    @DisplayName("Should not authenticate when no password is given")
    void shouldNotAuthenticateWhenNoPasswordIsGiven() {
        Authentication result = authenticationProvider.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated("admin", null));

        assertThat(result).isNull();
        verifyNoInteractions(backendApiClient);
    }

    @Test
    @DisplayName("Should fail when there is no web session to keep the token")
    void shouldFailWhenThereIsNoWebSessionToKeepTheToken() {
        RequestContextHolder.resetRequestAttributes();
        when(backendApiClient.authenticate("admin", PASSWORD))
                .thenReturn(tokenWithPayload("{\"authorities\":[\"ROLE_ADMIN\"]}"));

        assertThatThrownBy(() -> authenticationProvider.authenticate(loginAttempt("admin", PASSWORD)))
                .isInstanceOf(AuthenticationServiceException.class);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("malformedTokens")
    @DisplayName("Should reject malformed tokens without granting access or keeping them in the session")
    void shouldRejectMalformedTokensInsteadOfGrantingAccess(String description, String token) {
        when(backendApiClient.authenticate("admin", PASSWORD)).thenReturn(token);

        assertThatThrownBy(() -> authenticationProvider.authenticate(loginAttempt("admin", PASSWORD)))
                .isInstanceOf(AuthenticationServiceException.class);
        assertThat(request.getSession(false)).isNull();
    }

    @Test
    @DisplayName("Should ignore blank and non text roles but keep the valid ones")
    void shouldIgnoreBlankAndNonTextRolesButKeepTheValidOnes() {
        when(backendApiClient.authenticate("user1", PASSWORD))
                .thenReturn(tokenWithPayload("{\"authorities\":[\" \",42,\"ROLE_USER\"]}"));

        Authentication result = authenticationProvider.authenticate(loginAttempt("user1", PASSWORD));

        assertThat(result.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_USER");
    }

    @Test
    @DisplayName("Should only support username and password login attempts")
    void shouldOnlySupportUsernameAndPasswordLoginAttempts() {
        assertThat(authenticationProvider.supports(UsernamePasswordAuthenticationToken.class)).isTrue();
        assertThat(authenticationProvider.supports(AnonymousAuthenticationToken.class)).isFalse();
    }

    static Stream<Arguments> malformedTokens() {
        return Stream.of(
                Arguments.of("not three parts", "not-a-jwt"),
                Arguments.of("payload is not base64", "header.@@@.signature"),
                Arguments.of("payload is not json", tokenWithPayload("not json")),
                Arguments.of("roles are not a list", tokenWithPayload("{\"authorities\":\"ROLE_ADMIN\"}")),
                Arguments.of("roles list has no valid role", tokenWithPayload("{\"authorities\":[\"\",7]}")));
    }

    private UsernamePasswordAuthenticationToken loginAttempt(String username, String password) {
        return UsernamePasswordAuthenticationToken.unauthenticated(username, password);
    }

    private static String tokenWithPayload(String payloadJson) {
        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        String header = encoder.encodeToString("{\"alg\":\"HS256\"}".getBytes(StandardCharsets.UTF_8));
        String payload = encoder.encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
        return header + "." + payload + ".signature";
    }
}
