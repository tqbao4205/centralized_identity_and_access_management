package com.iam.userservice.service;

import com.iam.userservice.dto.CreateUserProfileRequest;
import com.iam.userservice.dto.UserProfileResponse;
import com.iam.userservice.entity.User;
import com.iam.userservice.mapper.UserMapper;
import com.iam.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public UserProfileResponse createUser(CreateUserProfileRequest request) {
        User user = userMapper.toEntity(request);
        User saved = userRepository.save(user);
        return userMapper.toResponse(saved);
    }

    @Transactional
    public UserProfileResponse getMyProfile(Jwt jwt) {
        String userId = jwt.getSubject();
        User user = userRepository.findById(userId)
                .orElseGet(() -> {
                    String email = jwt.getClaimAsString("email");
                    String username = jwt.getClaimAsString("preferred_username");
                    if (username == null || username.isBlank()) {
                        username = email != null ? email : userId;
                    }
                    User newUser = User.builder()
                            .id(userId)
                            .username(username)
                            .email(email != null ? email : userId + "@unknown.local")
                            .firstName(jwt.getClaimAsString("given_name"))
                            .lastName(jwt.getClaimAsString("family_name"))
                            .role("USER")
                            .enabled(true)
                            .build();
                    return userRepository.save(newUser);
                });
        return userMapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public Page<UserProfileResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::toResponse);
    }

    @Transactional
    public void updateUserRole(String userId, String role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        user.setRole(role);
        userRepository.save(user);
    }

    @Transactional
    public void updateUserStatus(String userId, boolean enabled) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        user.setEnabled(enabled);
        userRepository.save(user);
    }
}
