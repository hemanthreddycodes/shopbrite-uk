package com.shopbrite.service;

import com.shopbrite.dto.AuthResponse;
import com.shopbrite.dto.LoginRequest;
import com.shopbrite.dto.RegisterRequest;
import com.shopbrite.dto.UserResponse;
import com.shopbrite.enums.RoleType;
import com.shopbrite.exception.DuplicateEmailException;
import com.shopbrite.exception.InvalidCredentialsException;
import com.shopbrite.model.Role;
import com.shopbrite.model.User;
import com.shopbrite.repository.RoleRepository;
import com.shopbrite.repository.UserRepository;
import com.shopbrite.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    // New mock added for Slice 4
    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private Role customerRole;
    private User existingUser;

    @BeforeEach
    void setUp() {

        // Register request reused from Slice 3
        registerRequest = new RegisterRequest();
        registerRequest.setFirstName("Hemanth");
        registerRequest.setLastName("Chittamuri");
        registerRequest.setEmail("hemanth@shopbrite.co.uk");
        registerRequest.setPassword("mypassword123");

        // Login request for Slice 4 tests
        loginRequest = new LoginRequest();
        loginRequest.setEmail("hemanth@shopbrite.co.uk");
        loginRequest.setPassword("mypassword123");

        // Customer role
        customerRole = new Role(RoleType.ROLE_CUSTOMER);

        // A user that already exists in the database
        existingUser = new User();
        existingUser.setId(1L);
        existingUser.setFirstName("Hemanth");
        existingUser.setLastName("Chittamuri");
        existingUser.setEmail("hemanth@shopbrite.co.uk");
        existingUser.setPassword("hashedpassword");
        existingUser.setRoles(Set.of(customerRole));
    }

    // ── Slice 3 Tests ──────────────────────────────────

    @Test
    void register_givenValidRequest_returnsUserResponse() {
        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(roleRepository.findByName(RoleType.ROLE_CUSTOMER))
                .thenReturn(Optional.of(customerRole));
        when(passwordEncoder.encode(anyString()))
                .thenReturn("hashedpassword");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        UserResponse response = authService.register(registerRequest);

        assertNotNull(response);
        assertEquals("Hemanth", response.getFirstName());
        assertTrue(response.getRoles().contains("ROLE_CUSTOMER"));
        verify(passwordEncoder, times(1)).encode("mypassword123");
    }

    @Test
    void register_givenDuplicateEmail_throwsDuplicateEmailException() {
        when(userRepository.existsByEmail(any())).thenReturn(true);
        assertThrows(DuplicateEmailException.class, () ->
                authService.register(registerRequest));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_givenMissingRole_throwsRuntimeException() {
        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(roleRepository.findByName(any())).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () ->
                authService.register(registerRequest));
    }

    // ── Slice 4 Tests ──────────────────────────────────

    // Test 4 — Successful login returns AuthResponse with token
    @Test
    void login_givenValidCredentials_returnsAuthResponse() {

        // Arrange — user exists and password matches
        when(userRepository.findByEmail(loginRequest.getEmail()))
                .thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches(loginRequest.getPassword(),
                existingUser.getPassword())).thenReturn(true);
        when(jwtTokenProvider.generateToken(existingUser.getEmail()))
                .thenReturn("mocked.jwt.token");

        // Act
        AuthResponse response = authService.login(loginRequest);

        // Assert
        assertNotNull(response);
        assertEquals("mocked.jwt.token", response.getToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals("hemanth@shopbrite.co.uk", response.getEmail());
        verify(jwtTokenProvider, times(1))
                .generateToken(existingUser.getEmail());
    }

    // Test 5 — Wrong email throws InvalidCredentialsException
    @Test
    void login_givenWrongEmail_throwsInvalidCredentialsException() {

        // Arrange — user not found
        when(userRepository.findByEmail(anyString()))
                .thenReturn(Optional.empty());

        // Act and Assert
        assertThrows(InvalidCredentialsException.class, () ->
                authService.login(loginRequest));

        // Token should never be generated
        verify(jwtTokenProvider, never()).generateToken(anyString());
    }

    // Test 6 — Wrong password throws InvalidCredentialsException
    @Test
    void login_givenWrongPassword_throwsInvalidCredentialsException() {

        // Arrange — user found but password doesn't match
        when(userRepository.findByEmail(loginRequest.getEmail()))
                .thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches(anyString(), anyString()))
                .thenReturn(false);

        // Act and Assert
        assertThrows(InvalidCredentialsException.class, () ->
                authService.login(loginRequest));

        // Token should never be generated
        verify(jwtTokenProvider, never()).generateToken(anyString());
    }
}