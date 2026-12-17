package com.iam.userservice.controller;

import com.iam.userservice.dto.CreateUserProfileRequest;
import com.iam.userservice.dto.UpdateUserRoleInternalRequest;
import com.iam.userservice.dto.UpdateUserStatusInternalRequest;
import com.iam.userservice.dto.UserProfileResponse;
import com.iam.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/internal")
    @PreAuthorize("""
            authentication.token.claims['azp'] == 'identity-service-admin'
            and hasAuthority('ROLE_USER_CREATE')
            """)
    public ResponseEntity<UserProfileResponse> createUserInternal(@Valid @RequestBody CreateUserProfileRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMyProfile(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(userService.getMyProfile(jwt));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('USER_READ')")
    public ResponseEntity<Page<UserProfileResponse>> getAllUsers(Pageable pageable) {
        return ResponseEntity.ok(userService.getAllUsers(pageable));
    }

    @PutMapping("/internal/{id}/role")
    @PreAuthorize("authentication.token.claims['azp'] == 'identity-service-admin'")
    public ResponseEntity<Void> updateUserRoleInternal(
            @PathVariable String id,
            @Valid @RequestBody UpdateUserRoleInternalRequest request) {
        userService.updateUserRole(id, request.role());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/internal/{id}/status")
    @PreAuthorize("authentication.token.claims['azp'] == 'identity-service-admin'")
    public ResponseEntity<Void> updateUserStatusInternal(
            @PathVariable String id,
            @Valid @RequestBody UpdateUserStatusInternalRequest request) {
        userService.updateUserStatus(id, request.enabled());
        return ResponseEntity.noContent().build();
    }
}
