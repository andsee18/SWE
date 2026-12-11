package com.bookexchange.backendjava.controller;

import com.bookexchange.backendjava.model.RefreshToken;
import com.bookexchange.backendjava.model.User;
import com.bookexchange.backendjava.security.JwtTokenUtil;
import com.bookexchange.backendjava.service.RefreshTokenService;
import com.bookexchange.backendjava.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtTokenUtil jwtTokenUtil;

    @MockBean
    private RefreshTokenService refreshTokenService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void register_ValidUser_Returns201() throws Exception {
        User user = new User();
        user.setUsername("newuser");
        user.setPassword("password");
        user.setEmail("new@example.com");
        user.setId(10L);

        when(userService.register(any(User.class))).thenReturn(user);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("newuser"))
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void register_ExistingUser_Returns400() throws Exception {
        User user = new User();
        user.setUsername("existinguser");

        when(userService.register(any(User.class))).thenThrow(new IllegalArgumentException("Username already exists"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Username already exists"));
    }

    @Test
    void login_InvalidCredentials_Returns401() throws Exception {
        User loginRequest = new User();
        loginRequest.setUsername("wronguser");
        loginRequest.setPassword("wrongpass");

        when(userService.authenticate("wronguser", "wrongpass")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid credentials"));

        verify(jwtTokenUtil, never()).generateToken(any(), any());
        verify(refreshTokenService, never()).createRefreshToken(any());
    }

    @Test
    void login_ValidCredentials_ReturnsAccessTokenAndRefreshCookie() throws Exception {
        User user = new User();
        user.setId(42L);
        user.setUsername("anna_reader");
        user.setPassword("BookSwap42!");
        user.setRole("USER");

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("refresh-test-token");
        when(userService.authenticate("anna_reader", "BookSwap42!")).thenReturn(Optional.of(user));
        when(jwtTokenUtil.generateToken(42L, "USER")).thenReturn("signed-access-token");
        when(refreshTokenService.createRefreshToken(user)).thenReturn(refreshToken);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("username", "anna_reader", "password", "BookSwap42!"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("incorrect-access-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.userId").value(42))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(header().string("Set-Cookie",
                        org.hamcrest.Matchers.containsString("refreshToken=refresh-test-token")))
                .andExpect(header().string("Set-Cookie",
                        org.hamcrest.Matchers.containsString("HttpOnly")));
    }
}
