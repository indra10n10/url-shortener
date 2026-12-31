
package com.urlshortener.controller;

import com.urlshortener.entity.User;
import com.urlshortener.entity.Url;
import com.urlshortener.repository.ClickEventRepository;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalyticsControllerTest {

    @Mock
    private ClickEventRepository clickEventRepository;

    @Mock
    private UrlRepository urlRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AnalyticsController analyticsController;

    private User user1;
    private User user2;
    private Url url;

    @BeforeEach
    void setUp() {

        user1 = mock(User.class);
        user2 = mock(User.class);
        url = mock(Url.class);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateUser(String username, String role) {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        Collections.singletonList(
                                new org.springframework.security.core.authority.SimpleGrantedAuthority(
                                        "ROLE_" + role
                                )
                        )
                )
        );
    }

    @Test
    void userCanAccessOwnAnalytics() {

        authenticateUser("indra", "USER");

        when(userRepository.findByUsername("indra"))
                .thenReturn(Optional.of(user1));

        when(urlRepository.findByShortCodeAndUser("abc123", user1))
                .thenReturn(Optional.of(url));

        when(clickEventRepository.countByShortCode("abc123"))
                .thenReturn(10L);

        var response = analyticsController.getTotalClicks("abc123");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(10L, response.getBody());
    }

    @Test
    void userCannotAccessAnotherUsersAnalytics() {

        authenticateUser("indra", "USER");

        when(userRepository.findByUsername("indra"))
                .thenReturn(Optional.of(user1));

        when(urlRepository.findByShortCodeAndUser("xyz789", user1))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> analyticsController.getTotalClicks("xyz789")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void adminCanAccessAnotherUsersAnalytics() {

        authenticateUser("admin", "ADMIN");

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(user2));

        when(urlRepository.findByShortCode("abc123"))
                .thenReturn(Optional.of(url));

        when(clickEventRepository.countByShortCode("abc123"))
                .thenReturn(20L);

        var response = analyticsController.getTotalClicks("abc123");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(20L, response.getBody());
    }

    @Test
    void adminCannotAccessNonexistentShortCode() {

        authenticateUser("admin", "ADMIN");

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(user2));

        when(urlRepository.findByShortCode("unknown"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> analyticsController.getTotalClicks("unknown")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void unauthenticatedRequestIsNotAuthorized() {

        SecurityContextHolder.clearContext();

        assertThrows(
                NullPointerException.class,
                () -> analyticsController.getTotalClicks("abc123")
        );
    }


    @Test
    void userCanAccessOwnClickHistory() {

        authenticateUser("indra", "USER");

        when(userRepository.findByUsername("indra"))
                .thenReturn(Optional.of(user1));

        when(urlRepository.findByShortCodeAndUser("abc123", user1))
                .thenReturn(Optional.of(url));

        when(clickEventRepository.findByShortCode("abc123"))
                .thenReturn(Collections.emptyList());

        var response = analyticsController.getClickHistory("abc123");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void userCannotAccessAnotherUsersClickHistory() {

        authenticateUser("indra", "USER");

        when(userRepository.findByUsername("indra"))
                .thenReturn(Optional.of(user1));

        when(urlRepository.findByShortCodeAndUser("xyz789", user1))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> analyticsController.getClickHistory("xyz789")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void adminCanAccessClickHistory() {

        authenticateUser("admin", "ADMIN");

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(user2));

        when(urlRepository.findByShortCode("abc123"))
                .thenReturn(Optional.of(url));

        when(clickEventRepository.findByShortCode("abc123"))
                .thenReturn(Collections.emptyList());

        var response = analyticsController.getClickHistory("abc123");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void userCanAccessOwnDailyStatistics() {

        authenticateUser("indra", "USER");

        when(userRepository.findByUsername("indra"))
                .thenReturn(Optional.of(user1));

        when(urlRepository.findByShortCodeAndUser("abc123", user1))
                .thenReturn(Optional.of(url));

        when(clickEventRepository.getDailyClickStats("abc123"))
                .thenReturn(Collections.emptyList());

        var response = analyticsController.getDailyClickStats("abc123");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void userCannotAccessAnotherUsersDailyStatistics() {

        authenticateUser("indra", "USER");

        when(userRepository.findByUsername("indra"))
                .thenReturn(Optional.of(user1));

        when(urlRepository.findByShortCodeAndUser("xyz789", user1))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> analyticsController.getDailyClickStats("xyz789")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void adminCanAccessDailyStatistics() {

        authenticateUser("admin", "ADMIN");

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(user2));

        when(urlRepository.findByShortCode("abc123"))
                .thenReturn(Optional.of(url));

        when(clickEventRepository.getDailyClickStats("abc123"))
                .thenReturn(Collections.emptyList());

        var response = analyticsController.getDailyClickStats("abc123");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

}
