package com.iam.identityservice.controller;

import com.iam.identityservice.dto.CreateUserRequest;
import com.iam.identityservice.dto.CreateUserResponse;
import com.iam.identityservice.dto.UpdateUserRoleRequest;
import com.iam.identityservice.dto.UpdateUserStatusRequest;
import com.iam.identityservice.service.KeycloakAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/identity/users")
@RequiredArgsConstructor
public class UserIdentityController {

    private final KeycloakAdminService keycloakAdminService;

    @PostMapping
    public ResponseEntity<CreateUserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(keycloakAdminService.createUser(request));
    }

    @PutMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('ROLE_UPDATE')")
    public ResponseEntity<Void> updateUserRole(
            @PathVariable String id,
            @Valid @RequestBody UpdateUserRoleRequest request) {
        keycloakAdminService.updateUserRole(id, request.role());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('USER_LOCK')")
    public ResponseEntity<Void> updateUserStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateUserStatusRequest request) {
        keycloakAdminService.updateUserStatus(id, request.enabled());
        return ResponseEntity.noContent().build();
    }
}
