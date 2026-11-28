package com.driveease.user.controller;

import com.driveease.user.dto.LoginResponse;
import com.driveease.user.dto.RegisterRequest;
import com.driveease.user.dto.RegisterResponse;
import com.driveease.user.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

class AuthControllerTest {

    private UserService userService;
    private MockMvc mockMvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        userService = mock(UserService.class);

        AuthController authController =
                new AuthController(userService);

        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(authController)
                .setValidator(validator)
                .build();
    }

    @Test
    void registerValidUserShouldReturnCreated() throws Exception {

        when(userService.register(any(RegisterRequest.class)))
                .thenReturn(new RegisterResponse(
                        1L,
                        "Rohith",
                        "rohith@example.com",
                        "9876543210",
                        "CUSTOMER",
                        "Registration successful"
                ));

        String requestBody = """
                {
                    "name": "Rohith",
                    "email": "rohith@example.com",
                    "password": "Test123",
                    "phone": "9876543210"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email")
                        .value("rohith@example.com"));

        verify(userService).register(any(RegisterRequest.class));
    }

    @Test
    void loginValidUserShouldReturnOk() throws Exception {

        when(userService.login(any()))
                .thenReturn(new LoginResponse(
                        "test-jwt-token",
                        1L,
                        "Rohith",
                        "rohith@example.com",
                        "CUSTOMER",
                        "Login successful"
                ));

        String requestBody = """
                {
                    "email": "rohith@example.com",
                    "password": "Test123"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token")
                        .value("test-jwt-token"))
                .andExpect(jsonPath("$.email")
                        .value("rohith@example.com"));

        verify(userService).login(any());
    }

    @Test
    void registerWithoutRequiredFieldsShouldReturnBadRequest()
            throws Exception {

        String requestBody = """
                {
                    "name": "",
                    "email": "",
                    "password": "",
                    "phone": ""
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(userService, never())
                .register(any(RegisterRequest.class));
    }
}