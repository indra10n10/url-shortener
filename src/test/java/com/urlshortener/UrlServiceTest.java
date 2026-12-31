
package com.urlshortener;

import com.urlshortener.entity.User;
import com.urlshortener.entity.Url;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.repository.UserRepository;
import com.urlshortener.service.UrlService;
import com.urlshortener.util.ShortCodeGenerator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

    @Mock
    private UrlRepository urlRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ShortCodeGenerator shortCodeGenerator;

    @InjectMocks
    private UrlService urlService;

    private User user;

    @BeforeEach
    void setUp() {

        user = mock(User.class);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "indra",
                        null,
                        java.util.Collections.emptyList()
                )
        );

        lenient().when(userRepository.findByUsername("indra"))
                .thenReturn(Optional.of(user));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shortenUrlSuccessfully() {

        String originalUrl = "https://www.google.com";

        when(urlRepository.existsByShortCode("google123"))
                .thenReturn(false);

        when(urlRepository.save(any(Url.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Url result = urlService.shortenUrl(
                originalUrl,
                null,
                "google123"
        );

        assertNotNull(result);
        assertEquals("google123", result.getShortCode());
        assertEquals(originalUrl, result.getOriginalUrl());
        assertSame(user, result.getUser());

        verify(urlRepository).save(any(Url.class));
    }

    @Test
    void shortenUrlWithDuplicateCodeShouldThrowException() {

        when(urlRepository.existsByShortCode("google123"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> urlService.shortenUrl(
                        "https://www.google.com",
                        null,
                        "google123"
                )
        );

        verify(urlRepository, never()).save(any(Url.class));
    }

    @Test
    void shortenUrlWithPastExpirationShouldThrowException() {

        LocalDateTime pastDate = LocalDateTime.now().minusDays(1);

        assertThrows(
                IllegalArgumentException.class,
                () -> urlService.shortenUrl(
                        "https://www.google.com",
                        pastDate,
                        "google123"
                )
        );

        verify(urlRepository, never()).save(any(Url.class));
    }
}
