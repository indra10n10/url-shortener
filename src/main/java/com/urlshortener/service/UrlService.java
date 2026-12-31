
package com.urlshortener.service;

import com.urlshortener.entity.Url;
import com.urlshortener.entity.User;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.repository.UserRepository;
import com.urlshortener.util.ShortCodeGenerator;

import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UrlService {

    private final UrlRepository urlRepository;
    private final UserRepository userRepository;
    private final ShortCodeGenerator shortCodeGenerator;

    public UrlService(
            UrlRepository urlRepository,
            UserRepository userRepository,
            ShortCodeGenerator shortCodeGenerator) {

        this.urlRepository = urlRepository;
        this.userRepository = userRepository;
        this.shortCodeGenerator = shortCodeGenerator;
    }

    // Get authenticated user
    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {
            throw new IllegalStateException("User is not authenticated");
        }

        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("User not found"));
    }

    // Shorten URL
    public Url shortenUrl(
            String originalUrl,
            LocalDateTime expiresAt,
            String customShortCode) {

        if (expiresAt != null &&
                !expiresAt.isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Expiration date must be in the future");
        }

        String shortCode;

        if (customShortCode != null &&
                !customShortCode.isBlank()) {

            if (urlRepository.existsByShortCode(customShortCode)) {
                throw new IllegalArgumentException(
                        "Custom short code is already taken");
            }

            shortCode = customShortCode;

        } else {

            do {
                shortCode = shortCodeGenerator.generateCode();
            } while (urlRepository.existsByShortCode(shortCode));
        }

        User user = getCurrentUser();

        Url url = new Url(
                shortCode,
                originalUrl,
                LocalDateTime.now(),
                expiresAt
        );

        url.setUser(user);

        return urlRepository.save(url);
    }

    // Get URL by short code
    public Optional<Url> getUrlByShortCode(String shortCode) {
        return urlRepository.findByShortCode(shortCode);
    }

    // Check short code existence
    public boolean shortCodeExists(String shortCode) {
        return urlRepository.existsByShortCode(shortCode);
    }

    // Get only current user's URLs
    public List<Url> getAllUrls() {
        User user = getCurrentUser();
        return urlRepository.findAllByUser(user);
    }

    // Get URL only if it belongs to current user
    public Optional<Url> getOwnedUrl(String shortCode) {

        User user = getCurrentUser();

        return urlRepository.findByShortCodeAndUser(
                shortCode,
                user
        );
    }

    // Update only owned URLs
    public Optional<Url> updateUrl(
            String shortCode,
            String originalUrl,
            LocalDateTime expiresAt) {

        if (expiresAt != null &&
                !expiresAt.isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Expiration date must be in the future");
        }

        return getOwnedUrl(shortCode).map(url -> {

            if (originalUrl != null && !originalUrl.isBlank()) {
                url.setOriginalUrl(originalUrl);
            }

            url.setExpiresAt(expiresAt);

            return urlRepository.save(url);
        });
    }

    // Delete only owned URLs
    public boolean deleteUrl(String shortCode) {

        Optional<Url> url = getOwnedUrl(shortCode);

        if (url.isEmpty()) {
            return false;
        }

        urlRepository.delete(url.get());

        return true;
    }
}
