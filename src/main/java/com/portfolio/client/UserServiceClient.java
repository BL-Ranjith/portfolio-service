package com.portfolio.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.exception.UnauthorizedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;

@Component
public class UserServiceClient {

    private static final Logger log = LoggerFactory.getLogger(UserServiceClient.class);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final RestClient restClient;
    private final String mePath;
    private final String internalSecret;
    private volatile boolean validateViaMe;

    public UserServiceClient(
            RestClient.Builder restClientBuilder,
            String userServiceUrl,
            String mePath,
            String internalSecret) {
        this(restClientBuilder, userServiceUrl, mePath, internalSecret, true);
    }

    @Autowired
    public UserServiceClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.user-service.url:https://userservice-gcm3.onrender.com}") String userServiceUrl,
            @Value("${app.user-service.me-path:/api/users/me}") String mePath,
            @Value("${app.internal.secret:}") String internalSecret,
            @Value("${app.user-service.validate-via-me:false}") boolean validateViaMe) {
        this.restClient = restClientBuilder.baseUrl(Objects.requireNonNull(userServiceUrl, "userServiceUrl must not be null")).build();
        this.mePath = Objects.requireNonNull(mePath, "mePath must not be null");
        this.internalSecret = internalSecret;
        this.validateViaMe = validateViaMe;
    }

    /**
     * Resolves the authenticated user identifier either by validating the Bearer
     * token
     * against user-service (when enabled) or by reading the JWT payload / X-User-Id
     * header.
     */
    public String resolveUserId(String authorizationHeader, String userIdHeader) {
        if (hasValidBearerPrefix(authorizationHeader)) {
            if (validateViaMe) {
                return fetchUserIdFromUserService(authorizationHeader, userIdHeader);
            }
            String resolved = resolveFromFallback(authorizationHeader, userIdHeader);
            if (resolved != null) {
                return resolved;
            }
            throw new UnauthorizedException("Invalid or expired token");
        }
        if (userIdHeader != null && !userIdHeader.isBlank()) {
            return userIdHeader.trim();
        }
        return "default-user";
    }

    private boolean hasValidBearerPrefix(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return false;
        }
        String token = authorizationHeader.substring(7).trim();
        return !token.isBlank() && !"null".equalsIgnoreCase(token) && !"undefined".equalsIgnoreCase(token);
    }

    private String fetchUserIdFromUserService(String authorizationHeader, String userIdHeader) {
        try {
            RestClient.RequestHeadersSpec<?> spec = restClient.get()
                    .uri(Objects.requireNonNull(mePath, "mePath must not be null"))
                    .header(HttpHeaders.AUTHORIZATION, authorizationHeader);

            if (internalSecret != null && !internalSecret.isBlank()) {
                spec = spec.header("X-Internal-Secret", internalSecret);
            }

            JsonNode body = spec.retrieve().body(JsonNode.class);
            String resolved = extractIdentityField(body);
            if (resolved != null) {
                log.debug("Resolved user '{}' from user-service", resolved);
                return resolved;
            }
            throw new UnauthorizedException("Unable to resolve user identity from user-service");
        } catch (RestClientResponseException ex) {
            HttpStatusCode status = ex.getStatusCode();
            if (status.value() == 400 || status.value() == 404) {
                log.warn(
                        "user-service endpoint {} returned {}; disabling remote /me lookup and falling back to JWT/header identity",
                        mePath, status.value());
                this.validateViaMe = false;
                String fallback = resolveFromFallback(authorizationHeader, userIdHeader);
                if (fallback != null) {
                    return fallback;
                }
            }
            log.warn("user-service rejected token with status {}: {}", status.value(), ex.getResponseBodyAsString());
            throw new UnauthorizedException("Invalid or expired token");
        } catch (UnauthorizedException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Failed to connect to user-service at {}: {}", mePath, ex.getMessage());
            throw new IllegalStateException("Authentication service (user-service) is unreachable: " + ex.getMessage(),
                    ex);
        }
    }

    private String resolveFromFallback(String authorizationHeader, String userIdHeader) {
        if (userIdHeader != null && !userIdHeader.isBlank()) {
            return userIdHeader.trim();
        }
        String token = authorizationHeader.substring(7).trim();
        String[] parts = token.split("\\.");
        if (parts.length >= 2) {
            try {
                byte[] decoded = Base64.getUrlDecoder().decode(parts[1]);
                JsonNode payload = OBJECT_MAPPER.readTree(new String(decoded, StandardCharsets.UTF_8));
                String identity = extractIdentityField(payload);
                if (identity != null) {
                    return identity;
                }
            } catch (Exception e) {
                log.debug("Failed to decode JWT payload fallback: {}", e.getMessage());
            }
        }
        return null;
    }

    private String extractIdentityField(JsonNode node) {
        if (node == null) {
            return null;
        }
        for (String field : new String[] { "email", "username", "userId", "sub", "id" }) {
            if (node.hasNonNull(field) && !node.get(field).asText().isBlank()) {
                return node.get(field).asText();
            }
        }
        return null;
    }
}
