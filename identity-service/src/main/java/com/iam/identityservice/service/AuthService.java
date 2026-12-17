package com.iam.identityservice.service;

import com.iam.identityservice.config.KeycloakConfig;
import com.iam.identityservice.dto.LoginRequest;
import com.iam.identityservice.dto.LoginResponse;
import com.iam.identityservice.dto.LogoutRequest;
import com.iam.identityservice.dto.RefreshTokenRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private static final String OIDC_BASE_PATH = "/realms/{realm}/protocol/openid-connect";

    private final RestClient restClient;
    private final KeycloakConfig keycloakConfig;

    public AuthService(KeycloakConfig keycloakConfig) {
        this.keycloakConfig = keycloakConfig;
        this.restClient = RestClient.builder()
                .baseUrl(keycloakConfig.getServerUrl())
                .build();
    }

    public LoginResponse login(LoginRequest request) {
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "password");
        formData.add("client_id", keycloakConfig.getAuthClientId());
        formData.add("username", request.username());
        formData.add("password", request.password());

        return postForm("/token", formData, LoginResponse.class, HttpStatus.UNAUTHORIZED, "Invalid username or password");
    }

    public void logout(LogoutRequest request) {
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("client_id", keycloakConfig.getAuthClientId());
        formData.add("refresh_token", request.refreshToken());

        postForm("/logout", formData, Void.class, HttpStatus.BAD_REQUEST, "Failed to logout");
    }

    public LoginResponse refreshToken(RefreshTokenRequest request) {
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "refresh_token");
        formData.add("client_id", keycloakConfig.getAuthClientId());
        formData.add("refresh_token", request.refreshToken());

        return postForm("/token", formData, LoginResponse.class, HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token");
    }

    private <T> T postForm(
            String endpoint,
            MultiValueMap<String, String> formData,
            Class<T> responseType,
            HttpStatus errorStatus,
            String errorMessage) {
        try {
            var responseSpec = restClient.post()
                    .uri(OIDC_BASE_PATH + endpoint, keycloakConfig.getRealm())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(formData)
                    .retrieve();
            return responseType == Void.class ? null : responseSpec.body(responseType);
        } catch (HttpClientErrorException ex) {
            throw new ResponseStatusException(errorStatus, errorMessage, ex);
        }
    }
}
