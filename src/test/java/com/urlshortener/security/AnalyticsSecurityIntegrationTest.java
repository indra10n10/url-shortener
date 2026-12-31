
package com.urlshortener.security;

import com.urlshortener.config.SecurityConfig;
import com.urlshortener.entity.User;
import com.urlshortener.entity.Url;

import com.urlshortener.repository.UserRepository;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.repository.ClickEventRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = com.urlshortener.controller.AnalyticsController.class
)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        JwtService.class,
        CustomUserDetailsService.class,
        AnalyticsSecurityIntegrationTest.MockConfig.class
})
class AnalyticsSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UrlRepository urlRepository;

    @Autowired
    private ClickEventRepository clickEventRepository;

    @BeforeEach
    void setUp() {
        reset(userRepository, urlRepository, clickEventRepository);
    }

    @TestConfiguration
    static class MockConfig {

        @Bean
        UserRepository userRepository() {
            return mock(UserRepository.class);
        }

        @Bean
        UrlRepository urlRepository() {
            return mock(UrlRepository.class);
        }

        @Bean
        ClickEventRepository clickEventRepository() {
            return mock(ClickEventRepository.class);
        }
    }

    private String generateToken(String username, String role) {

        when(userRepository.findByUsername(username))
                .thenReturn(Optional.of(createUser(username, role)));

        return jwtService.generateToken(username);
    }

    private User createUser(String username, String role) {

        User user = new User();

        user.setUsername(username);
        user.setPassword("password");
        user.setRole(role);

        return user;
    }

    @Test
    void unauthenticatedRequestShouldReturn401() throws Exception {

        mockMvc.perform(get("/api/analytics/abc123"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidJwtShouldReturn401() throws Exception {

        mockMvc.perform(
                get("/api/analytics/abc123")
                        .header("Authorization", "Bearer invalid-token")
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void requestWithoutBearerPrefixShouldReturn401() throws Exception {

        mockMvc.perform(
                get("/api/analytics/abc123")
                        .header("Authorization", "invalid-token")
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void userCanAccessOwnAnalytics() throws Exception {

        User user = createUser("indra", "USER");

        when(userRepository.findByUsername("indra"))
                .thenReturn(Optional.of(user));

        when(urlRepository.findByShortCodeAndUser("abc123", user))
                .thenReturn(Optional.of(mock(Url.class)));

        when(clickEventRepository.countByShortCode("abc123"))
                .thenReturn(10L);

        String token = jwtService.generateToken("indra");

        mockMvc.perform(
                get("/api/analytics/abc123")
                        .header("Authorization", "Bearer " + token)
        ).andExpect(status().isOk());
    }

    @Test
    void userCannotAccessAnotherUsersAnalytics() throws Exception {

        User user = createUser("indra", "USER");

        when(userRepository.findByUsername("indra"))
                .thenReturn(Optional.of(user));

        when(urlRepository.findByShortCodeAndUser("xyz789", user))
                .thenReturn(Optional.empty());

        String token = jwtService.generateToken("indra");

        mockMvc.perform(
                get("/api/analytics/xyz789")
                        .header("Authorization", "Bearer " + token)
        ).andExpect(status().isNotFound());
    }

    @Test
    void adminCanAccessAnotherUsersAnalytics() throws Exception {

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(createUser("admin", "ADMIN")));

        when(urlRepository.findByShortCode("abc123"))
                .thenReturn(Optional.of(mock(Url.class)));

        when(clickEventRepository.countByShortCode("abc123"))
                .thenReturn(20L);

        String token = jwtService.generateToken("admin");

        mockMvc.perform(
                get("/api/analytics/abc123")
                        .header("Authorization", "Bearer " + token)
        ).andExpect(status().isOk());
    }

    @Test
    void userCannotAccessAnotherUsersClickHistory() throws Exception {

        User user = createUser("indra", "USER");

        when(userRepository.findByUsername("indra"))
                .thenReturn(Optional.of(user));

        when(urlRepository.findByShortCodeAndUser("xyz789", user))
                .thenReturn(Optional.empty());

        String token = jwtService.generateToken("indra");

        mockMvc.perform(
                get("/api/analytics/xyz789/history")
                        .header("Authorization", "Bearer " + token)
        ).andExpect(status().isNotFound());
    }

    @Test
    void userCannotAccessAnotherUsersDailyStatistics() throws Exception {

        User user = createUser("indra", "USER");

        when(userRepository.findByUsername("indra"))
                .thenReturn(Optional.of(user));

        when(urlRepository.findByShortCodeAndUser("xyz789", user))
                .thenReturn(Optional.empty());

        String token = jwtService.generateToken("indra");

        mockMvc.perform(
                get("/api/analytics/xyz789/daily")
                        .header("Authorization", "Bearer " + token)
        ).andExpect(status().isNotFound());
    }

    @Test
    void adminCanAccessAnotherUsersClickHistory() throws Exception {

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(createUser("admin", "ADMIN")));

        when(urlRepository.findByShortCode("abc123"))
                .thenReturn(Optional.of(mock(Url.class)));

        when(clickEventRepository.findByShortCode("abc123"))
                .thenReturn(Collections.emptyList());

        String token = jwtService.generateToken("admin");

        mockMvc.perform(
                get("/api/analytics/abc123/history")
                        .header("Authorization", "Bearer " + token)
        ).andExpect(status().isOk());
    }

    @Test
    void adminCanAccessAnotherUsersDailyStatistics() throws Exception {

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(createUser("admin", "ADMIN")));

        when(urlRepository.findByShortCode("abc123"))
                .thenReturn(Optional.of(mock(Url.class)));

        when(clickEventRepository.getDailyClickStats("abc123"))
                .thenReturn(Collections.emptyList());

        String token = jwtService.generateToken("admin");

        mockMvc.perform(
                get("/api/analytics/abc123/daily")
                        .header("Authorization", "Bearer " + token)
        ).andExpect(status().isOk());
    }
}
