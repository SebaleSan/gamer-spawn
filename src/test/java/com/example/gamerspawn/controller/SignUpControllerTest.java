package com.example.gamerspawn.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import com.example.gamerspawn.client.BackendApiClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.ui.ConcurrentModel;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

@ExtendWith(MockitoExtension.class)
class SignUpControllerTest {

    private static final String USERNAME = "newplayer";
    private static final String EMAIL = "newplayer@correo.cl";
    private static final String PASSWORD = "Sup3rSecret!";

    @Mock
    private BackendApiClient backendApiClient;

    @InjectMocks
    private SignUpController signUpController;

    private final ConcurrentModel model = new ConcurrentModel();

    @Test
    @DisplayName("Should register user and redirect to login")
    void shouldRegisterUserAndRedirectToLogin() {
        String view = signUpController.register(USERNAME, EMAIL, PASSWORD, model);

        verify(backendApiClient).register(USERNAME, EMAIL, PASSWORD);
        assertThat(view).isEqualTo("redirect:/login?registered");
    }

    @Test
    @DisplayName("Should show an error and keep the form without the password when the user already exists")
    void shouldShowAnErrorAndKeepTheFormWithoutThePasswordWhenTheUserAlreadyExists() {
        doThrow(HttpClientErrorException.create(HttpStatus.CONFLICT, "Conflict", null, null, null))
                .when(backendApiClient).register(USERNAME, EMAIL, PASSWORD);

        String view = signUpController.register(USERNAME, EMAIL, PASSWORD, model);

        assertThat(view).isEqualTo("sign-up");
        assertThat(model.getAttribute("errorMessage")).isEqualTo("El usuario o el correo ya están registrados.");
        assertThat(model.getAttribute("username")).isEqualTo(USERNAME);
        assertThat(model.getAttribute("email")).isEqualTo(EMAIL);
        assertThat(model.asMap()).doesNotContainValue(PASSWORD);
    }

    @Test
    @DisplayName("Should explain the rules when the backend rejects the data")
    void shouldExplainTheRulesWhenTheBackendRejectsTheData() {
        doThrow(HttpClientErrorException.create(HttpStatus.BAD_REQUEST, "Bad Request", null, null, null))
                .when(backendApiClient).register(USERNAME, EMAIL, "short");

        String view = signUpController.register(USERNAME, EMAIL, "short", model);

        assertThat(view).isEqualTo("sign-up");
        assertThat((String) model.getAttribute("errorMessage")).startsWith("Revisa los datos");
    }

    @Test
    @DisplayName("Should show the sign up form")
    void shouldShowTheSignUpForm() {
        assertThat(signUpController.signUp()).isEqualTo("sign-up");
    }

    @Test
    @DisplayName("Should show a generic error and keep the form when the backend is unavailable")
    void shouldShowAGenericErrorAndKeepTheFormWhenTheBackendIsUnavailable() {
        doThrow(new ResourceAccessException("Backend down"))
                .when(backendApiClient).register(USERNAME, EMAIL, PASSWORD);

        String view = signUpController.register(USERNAME, EMAIL, PASSWORD, model);

        assertThat(view).isEqualTo("sign-up");
        assertThat(model.getAttribute("errorMessage"))
                .isEqualTo("No se pudo completar el registro. Intenta nuevamente más tarde.");
        assertThat(model.getAttribute("username")).isEqualTo(USERNAME);
        assertThat(model.asMap()).doesNotContainValue(PASSWORD);
    }
}
