
package com.urlshortener.controller;

import com.urlshortener.entity.ClickEvent;
import com.urlshortener.entity.Url;
import com.urlshortener.entity.User;
import com.urlshortener.dto.DailyClickStats;

import com.urlshortener.repository.ClickEventRepository;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final ClickEventRepository clickEventRepository;
    private final UrlRepository urlRepository;
    private final UserRepository userRepository;

    public AnalyticsController(
            ClickEventRepository clickEventRepository,
            UrlRepository urlRepository,
            UserRepository userRepository) {

        this.clickEventRepository = clickEventRepository;
        this.urlRepository = urlRepository;
        this.userRepository = userRepository;
    }

    // Verify URL ownership or ADMIN access
    private Url getAuthorizedUrl(String shortCode) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return urlRepository.findByShortCode(shortCode)
                    .orElseThrow(() ->
                            new org.springframework.web.server
                                    .ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "URL not found"));
        }

        return urlRepository.findByShortCodeAndUser(
                shortCode,
                currentUser
        ).orElseThrow(() ->
                new org.springframework.web.server
                        .ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "URL not found"));
    }

    // Get total clicks
    @GetMapping("/{shortCode}")
    public ResponseEntity<Long> getTotalClicks(
            @PathVariable String shortCode) {

        getAuthorizedUrl(shortCode);

        return ResponseEntity.ok(
                clickEventRepository.countByShortCode(shortCode)
        );
    }

    // Get complete click history
    @GetMapping("/{shortCode}/history")
    public ResponseEntity<List<ClickEvent>> getClickHistory(
            @PathVariable String shortCode) {

        getAuthorizedUrl(shortCode);

        return ResponseEntity.ok(
                clickEventRepository.findByShortCode(shortCode)
        );
    }

    // Get daily click statistics
    @GetMapping("/{shortCode}/daily")
    public ResponseEntity<List<DailyClickStats>> getDailyClickStats(
            @PathVariable String shortCode) {

        getAuthorizedUrl(shortCode);

        List<Object[]> results =
                clickEventRepository.getDailyClickStats(shortCode);

        List<DailyClickStats> dailyStats = new ArrayList<>();

        for (Object[] row : results) {

            LocalDate date =
                    ((java.sql.Date) row[0]).toLocalDate();

            long clicks =
                    ((Number) row[1]).longValue();

            dailyStats.add(new DailyClickStats(date, clicks));
        }

        return ResponseEntity.ok(dailyStats);
    }
}
