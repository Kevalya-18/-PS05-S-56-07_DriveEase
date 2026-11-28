package com.driveease.user;

import com.driveease.user.dto.LoginRequest;
import com.driveease.user.dto.LoginResponse;
import com.driveease.user.dto.RegisterRequest;
import com.driveease.user.dto.RegisterResponse;
import com.driveease.user.entity.Role;
import com.driveease.user.entity.User;
import com.driveease.user.repository.UserRepository;
import com.driveease.user.security.JwtUtil;
import com.driveease.user.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtUtil jwtUtil;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtUtil = mock(JwtUtil.class);

        userService = new UserService(
                userRepository,
                passwordEncoder,
                jwtUtil
        );
    }

    @Test
    void registerNewUserShouldSucceed() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Rohith");
        request.setEmail("rohith@example.com");
        request.setPassword("Test123");
        request.setPhone("9876543210");

        when(userRepository.existsByEmail("rohith@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Test123"))
                .thenReturn("encoded-password");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setName("Rohith");
        savedUser.setEmail("rohith@example.com");
        savedUser.setPassword("encoded-password");
        savedUser.setPhone("9876543210");
        savedUser.setRole(Role.CUSTOMER);

        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        RegisterResponse response = userService.register(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Rohith", response.getName());
        assertEquals("rohith@example.com", response.getEmail());
        assertEquals("CUSTOMER", response.getRole());
        assertEquals("Registration successful", response.getMessage());

        verify(passwordEncoder).encode("Test123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerExistingEmailShouldThrowException() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Rohith");
        request.setEmail("rohith@example.com");
        request.setPassword("Test123");
        request.setPhone("9876543210");

        when(userRepository.existsByEmail("rohith@example.com"))
                .thenReturn(true);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.register(request)
        );

        assertEquals("Email already registered", exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loginWithValidCredentialsShouldReturnToken() {

        LoginRequest request = new LoginRequest();
        request.setEmail("rohith@example.com");
        request.setPassword("Test123");

        User user = new User();
        user.setId(1L);
        user.setName("Rohith");
        user.setEmail("rohith@example.com");
        user.setPassword("encoded-password");
        user.setPhone("9876543210");
        user.setRole(Role.CUSTOMER);

        when(userRepository.findByEmail("rohith@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("Test123", "encoded-password"))
                .thenReturn(true);

        when(jwtUtil.generateToken(
                1L,
                "rohith@example.com",
                "CUSTOMER"
        )).thenReturn("test-jwt-token");

        LoginResponse response = userService.login(request);

        assertNotNull(response);
        assertEquals("test-jwt-token", response.getToken());
        assertEquals(1L, response.getUserId());
        assertEquals("rohith@example.com", response.getEmail());
        assertEquals("CUSTOMER", response.getRole());

        verify(passwordEncoder).matches("Test123", "encoded-password");
        verify(jwtUtil).generateToken(
                1L,
                "rohith@example.com",
                "CUSTOMER"
        );
    }

    @Test
    void loginWithUnknownEmailShouldThrowException() {

        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@example.com");
        request.setPassword("Test123");

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.login(request)
        );

        assertEquals("Invalid email or password", exception.getMessage());

        verify(jwtUtil, never()).generateToken(
                any(),
                any(),
                any()
        );
    }

    @Test
    void loginWithIncorrectPasswordShouldThrowException() {

        LoginRequest request = new LoginRequest();
        request.setEmail("rohith@example.com");
        request.setPassword("WrongPassword");

        User user = new User();
        user.setId(1L);
        user.setName("Rohith");
        user.setEmail("rohith@example.com");
        user.setPassword("encoded-password");
        user.setPhone("9876543210");
        user.setRole(Role.CUSTOMER);

        when(userRepository.findByEmail("rohith@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "WrongPassword",
                "encoded-password"
        )).thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.login(request)
        );

        assertEquals("Invalid email or password", exception.getMessage());

        verify(jwtUtil, never()).generateToken(
                any(),
                any(),
                any()
        );
    }

    @Test
    void getAllUsersShouldReturnUsers() {

        User firstUser = new User();
        firstUser.setId(1L);
        firstUser.setName("Rohith");
        firstUser.setEmail("rohith@example.com");
        firstUser.setPhone("9876543210");
        firstUser.setRole(Role.CUSTOMER);

        User secondUser = new User();
        secondUser.setId(2L);
        secondUser.setName("Admin");
        secondUser.setEmail("admin@example.com");
        secondUser.setPhone("9876543211");
        secondUser.setRole(Role.ADMIN);

        when(userRepository.findAll())
                .thenReturn(List.of(firstUser, secondUser));

        var responses = userService.getAllUsers();

        assertEquals(2, responses.size());
        assertEquals("rohith@example.com", responses.get(0).getEmail());
        assertEquals("CUSTOMER", responses.get(0).getRole());
        assertEquals("admin@example.com", responses.get(1).getEmail());
        assertEquals("ADMIN", responses.get(1).getRole());
    }
}