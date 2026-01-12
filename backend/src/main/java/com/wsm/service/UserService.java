package com.wsm.service;

import com.wsm.dto.request.ChangePasswordRequest;
import com.wsm.dto.request.CreateUserRequest;
import com.wsm.dto.request.UpdateUserRolesRequest;
import com.wsm.dto.response.PageResponse;
import com.wsm.dto.response.UserResponse;
import com.wsm.entity.Role;
import com.wsm.entity.User;
import com.wsm.exception.BusinessException;
import com.wsm.repository.RoleRepository;
import com.wsm.repository.UserRepository;
import com.wsm.security.SecurityUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityUtils securityUtils;

    // UC02: Create New User Account
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        log.info("Creating new user: {}", request.getUsername());

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Username already exists");
        }

        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already exists");
        }

        User user = User.builder()
            .name(request.getName())
            .username(request.getUsername())
            .email(request.getEmail())
            .passwordHash(request.getPassword() != null ? passwordEncoder.encode(request.getPassword()) : null)
            .roles(new HashSet<>())
            .build();

        // Assign roles
        if (request.getRoleCodes() != null && !request.getRoleCodes().isEmpty()) {
            Set<Role> roles = new HashSet<>();
            for (String roleCode : request.getRoleCodes()) {
                Role role = roleRepository.findByCode(roleCode)
                    .orElseThrow(() -> new EntityNotFoundException("Role not found: " + roleCode));
                roles.add(role);
            }
            user.setRoles(roles);
        }

        user = userRepository.save(user);
        log.info("User created successfully: {}", user.getId());

        return UserResponse.fromEntity(user);
    }

    // UC03: Assign User Roles
    @Transactional
    public UserResponse updateUserRoles(Long userId, UpdateUserRolesRequest request) {
        log.info("Updating roles for user: {}", userId);

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));

        Set<Role> newRoles = new HashSet<>();
        for (String roleCode : request.getRoleCodes()) {
            Role role = roleRepository.findByCode(roleCode)
                .orElseThrow(() -> new EntityNotFoundException("Role not found: " + roleCode));
            newRoles.add(role);
        }

        user.setRoles(newRoles);
        user = userRepository.save(user);
        log.info("User roles updated successfully: {}", userId);

        return UserResponse.fromEntity(user);
    }

    // UC04: Change Password
    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        String keycloakId = securityUtils.getCurrentUserKeycloakId()
            .orElseThrow(() -> new BusinessException("User not authenticated"));

        User user = userRepository.findByKeycloakId(keycloakId)
            .orElseGet(() -> {
                // For local users
                String username = securityUtils.getCurrentUsername()
                    .orElseThrow(() -> new BusinessException("User not found"));
                return userRepository.findByUsername(username)
                    .orElseThrow(() -> new EntityNotFoundException("User not found"));
            });

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("New password and confirm password do not match");
        }

        if (user.getPasswordHash() != null) {
            if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
                throw new BusinessException("Current password is incorrect");
            }
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        log.info("Password changed successfully for user: {}", user.getId());
    }

    // Get user by ID
    public UserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));
        return UserResponse.fromEntity(user);
    }

    // Get all users with pagination
    public PageResponse<UserResponse> getAllUsers(Pageable pageable) {
        Page<User> page = userRepository.findAllActive(pageable);
        return PageResponse.of(page, page.getContent().stream()
            .map(UserResponse::fromEntity)
            .toList());
    }

    // Search users
    public PageResponse<UserResponse> searchUsers(String keyword, Pageable pageable) {
        Page<User> page = userRepository.searchByKeyword(keyword, pageable);
        return PageResponse.of(page, page.getContent().stream()
            .map(UserResponse::fromEntity)
            .toList());
    }

    // Sync user from Keycloak
    @Transactional
    public User syncFromKeycloak(String keycloakId, String username, String name, String email) {
        Optional<User> existingUser = userRepository.findByKeycloakId(keycloakId);

        if (existingUser.isPresent()) {
            User user = existingUser.get();
            user.setName(name);
            user.setEmail(email);
            return userRepository.save(user);
        }

        // Check if user exists by username
        Optional<User> userByUsername = userRepository.findByUsername(username);
        if (userByUsername.isPresent()) {
            User user = userByUsername.get();
            user.setKeycloakId(keycloakId);
            user.setName(name);
            user.setEmail(email);
            return userRepository.save(user);
        }

        // Create new user
        User newUser = User.builder()
            .keycloakId(keycloakId)
            .username(username)
            .name(name)
            .email(email)
            .build();

        return userRepository.save(newUser);
    }

    // Delete user (soft delete)
    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));
        user.softDelete();
        userRepository.save(user);
        log.info("User soft deleted: {}", userId);
    }
}
