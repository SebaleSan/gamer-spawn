package com.example.gamerspawn.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.gamerspawn.security.CustomAuthenticationProvider;
import com.example.gamerspawn.security.WebSecurityConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = LoginController.class)
@Import(WebSecurityConfig.class)
class LoginControllerTest {

    private static final String LOGIN_ERROR = "Usuario o contrasena incorrectos.";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomAuthenticationProvider customAuthenticationProvider;

    @Test
    @DisplayName("Should show the login form with the fields Spring Security expects and a CSRF token")
    void shouldShowTheLoginFormWithTheFieldsSpringSecurityExpectsAndACsrfToken() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().string(containsString("name=\"username\"")))
                .andExpect(content().string(containsString("name=\"password\"")))
                .andExpect(content().string(containsString("name=\"_csrf\"")))
                .andExpect(content().string(not(containsString(LOGIN_ERROR))));
    }

    @Test
    @DisplayName("Should show an error message after a failed login")
    void shouldShowAnErrorMessageAfterAFailedLogin() throws Exception {
        mockMvc.perform(get("/login").param("error", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(LOGIN_ERROR)));
    }

    @Test
    @DisplayName("Should confirm the new account after registering")
    void shouldConfirmTheNewAccountAfterRegistering() throws Exception {
        mockMvc.perform(get("/login").param("registered", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Cuenta creada")));
    }
}
