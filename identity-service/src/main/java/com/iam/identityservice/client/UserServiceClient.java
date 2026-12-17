package com.iam.identityservice.client;

import com.iam.identityservice.filter.MdcLoggingFilter;
import org.keycloak.admin.client.Keycloak;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class UserServiceClient {

    private final RestClient restClient;
    private final Keycloak keycloak;

    public UserServiceClient(@Value("${user-service.url}") String userServiceUrl, Keycloak keycloak) {
        this.restClient = RestClient.builder()
                .baseUrl(userServiceUrl)
                .build();
        this.keycloak = keycloak;
    }

    public void updateUserRole(String userId, String role) {
        restClient.put()
                .uri("/api/users/internal/{id}/role", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + keycloak.tokenManager().getAccessTokenString())
                .header(MdcLoggingFilter.TRACE_ID_HEADER, currentTraceId())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("role", role))
                .retrieve()
                .toBodilessEntity();
    }

    public void updateUserStatus(String userId, boolean enabled) {
        restClient.patch()
                .uri("/api/users/internal/{id}/status", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + keycloak.tokenManager().getAccessTokenString())
                .header(MdcLoggingFilter.TRACE_ID_HEADER, currentTraceId())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("enabled", enabled))
                .retrieve()
                .toBodilessEntity();
    }

    private String currentTraceId() {
        String traceId = MDC.get(MdcLoggingFilter.TRACE_ID_KEY);
        return traceId != null ? traceId : "";
    }
}
