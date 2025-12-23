package com.foodordering.user.service;

import com.foodordering.common.exceptions.InvalidInputException;
import com.foodordering.common.exceptions.ResourceNotFoundException;
import com.foodordering.common.exceptions.UnauthorizedException;
import com.foodordering.common.models.User;
import com.foodordering.common.utils.IdGenerator;
import com.foodordering.common.utils.JwtTokenProvider;
import com.foodordering.user.dto.CreateUserRequest;
import com.foodordering.user.dto.LoginRequest;
import com.foodordering.user.dto.LoginResponse;
import com.foodordering.user.dto.UpdateUserRequest;
import com.foodordering.user.dto.UserResponse;
import com.foodordering.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    public UserResponse createUser(CreateUserRequest request) {
        validateCreateInput(request);

        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new InvalidInputException("Username already exists: " + request.getUsername());
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new InvalidInputException("Email already exists: " + request.getEmail());
        }

        User user = User.builder()
                .userId(IdGenerator.generateUserId())
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .address(request.getAddress())
                .isActive(true)
                .role("ROLE_USER")
                .build();

        return mapToUserResponse(userRepository.save(user));
    }

    public UserResponse getUserById(String userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        return mapToUserResponse(user);
    }

    public List<UserResponse> getAllActiveUsers() {
        return userRepository.findByIsActive(true)
                .stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    public UserResponse updateUser(String userId, UpdateUserRequest request) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        if (request.getEmail() != null && !request.getEmail().isBlank() && !request.getEmail().equals(user.getEmail())) {
            userRepository.findByEmail(request.getEmail()).ifPresent(existing -> {
                throw new InvalidInputException("Email already exists: " + request.getEmail());
            });
            user.setEmail(request.getEmail());
        }

        if (request.getFirstName() != null && !request.getFirstName().isBlank()) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null && !request.getLastName().isBlank()) {
            user.setLastName(request.getLastName());
        }
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());

        return mapToUserResponse(userRepository.save(user));
    }

    public void deactivateUser(String userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        user.setIsActive(false);
        userRepository.save(user);
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid username or password");
        }

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new UnauthorizedException("User account is inactive");
        }

        String token = jwtTokenProvider.generateToken(user);

        return LoginResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .token(token)
                .build();
    }

    public UserResponse validateToken(String token) {
        if (!jwtTokenProvider.validateToken(token)) {
            throw new UnauthorizedException("Invalid or expired token");
        }
        String userId = jwtTokenProvider.getUserIdFromToken(token);
        return getUserById(userId);
    }

    private void validateCreateInput(CreateUserRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new InvalidInputException("Username cannot be empty");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new InvalidInputException("Password cannot be empty");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new InvalidInputException("Email cannot be empty");
        }
        if (request.getFirstName() == null || request.getFirstName().isBlank()) {
            throw new InvalidInputException("First name cannot be empty");
        }
        if (request.getLastName() == null || request.getLastName().isBlank()) {
            throw new InvalidInputException("Last name cannot be empty");
        }
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phone(user.getPhone())
                .address(user.getAddress())
                .isActive(user.getIsActive())
                .role(user.getRole())
                .build();
    }
}
