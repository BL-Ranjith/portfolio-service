package com.portfolio.client;

import com.portfolio.exception.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class UserServiceClientTest {

    private MockRestServiceServer mockServer;
    private UserServiceClient userServiceClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        userServiceClient = new UserServiceClient(builder, "http://localhost:8082", "/api/users/me", "internal-sec");
    }

    @Test
    void resolveUserId_withBearerToken_callsUserServiceAndReturnsEmail() {
        mockServer.expect(requestTo("http://localhost:8082/api/users/me"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer valid-token"))
                .andExpect(header("X-Internal-Secret", "internal-sec"))
                .andRespond(withSuccess("{\"email\":\"ranji@gmail.com\"}", MediaType.APPLICATION_JSON));

        String userId = userServiceClient.resolveUserId("Bearer valid-token", null);

        assertThat(userId).isEqualTo("ranji@gmail.com");
        mockServer.verify();
    }

    @Test
    void resolveUserId_whenUserServiceRejectsToken_throwsUnauthorized() {
        mockServer.expect(requestTo("http://localhost:8082/api/users/me"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        assertThatThrownBy(() -> userServiceClient.resolveUserId("Bearer expired-token", null))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("Invalid or expired token");
        mockServer.verify();
    }

    @Test
    void resolveUserId_whenUserServiceReturns400_fallsBackToJwtSubject() {
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"ranji@gmail.com\"}".getBytes(StandardCharsets.UTF_8));
        String jwt = "header." + payload + ".signature";

        mockServer.expect(requestTo("http://localhost:8082/api/users/me"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST));

        String userId = userServiceClient.resolveUserId("Bearer " + jwt, null);

        assertThat(userId).isEqualTo("ranji@gmail.com");
        mockServer.verify();
    }

    @Test
    void resolveUserId_withBearerNull_fallsBackToDefaultUser() {
        String userId = userServiceClient.resolveUserId("Bearer null", null);
        assertThat(userId).isEqualTo("default-user");
    }

    @Test
    void resolveUserId_withXUserIdHeader_returnsHeaderWithoutCallingUserService() {
        String userId = userServiceClient.resolveUserId(null, "gateway-user@test.com");
        assertThat(userId).isEqualTo("gateway-user@test.com");
    }

    @Test
    void resolveUserId_withoutHeaders_returnsDefaultUser() {
        String userId = userServiceClient.resolveUserId(null, null);
        assertThat(userId).isEqualTo("default-user");
    }
}
