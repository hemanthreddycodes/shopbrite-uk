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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    // Added jwtTokenProvider to constructor
    public AuthServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder,
                           JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException(
                    "Email already in use: " + request.getEmail()
            );
        }

        // Get ROLE_CUSTOMER from database
        Role customerRole = roleRepository.findByName(RoleType.ROLE_CUSTOMER)
                .orElseThrow(() -> new RuntimeException(
                        "ROLE_CUSTOMER not found. Please seed the roles table."
                ));

        // Build the user object
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Assign role and save
        Set<Role> roles = new HashSet<>();
        roles.add(customerRole);
        user.setRoles(roles);
        User savedUser = userRepository.save(user);

        // Convert to DTO and return
        Set<String> roleNames = savedUser.getRoles()
                .stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        return new UserResponse(
                savedUser.getId(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getEmail(),
                roleNames,
                savedUser.getCreatedAt()
        );
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        // Step 1 — Find the user by email
        // If not found throw InvalidCredentialsException
        // We don't say "email not found" — vague message
        // prevents enumeration attacks
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException(
                        "Invalid email or password"
                ));

        // Step 2 — Check if the password matches
        // BCrypt compares plain password with stored hash
        if (!passwordEncoder.matches(request.getPassword(),
                user.getPassword())) {
            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        // Step 3 — Generate JWT token with the user's email
        String token = jwtTokenProvider.generateToken(user.getEmail());

        // Step 4 — Return token + basic user info
        return new AuthResponse(
                token,
                "Bearer",
                user.getEmail(),
                user.getFirstName()
        );
    }
}