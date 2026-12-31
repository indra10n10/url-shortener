
package com.urlshortener.controller;

import com.urlshortener.entity.Url;
import com.urlshortener.entity.ClickEvent;
import com.urlshortener.service.UrlService;
import com.urlshortener.repository.ClickEventRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

import java.net.URI;
import java.time.LocalDateTime;

@RestController
@Tag(name = "URL Redirection",
        description = "APIs for redirecting shortened URLs")
public class RedirectController {

    private final UrlService urlService;
    private final ClickEventRepository clickEventRepository;

    public RedirectController(
            UrlService urlService,
            ClickEventRepository clickEventRepository) {

        this.urlService = urlService;
        this.clickEventRepository = clickEventRepository;
    }

    @GetMapping("/{shortCode}")
    @Operation(
            summary = "Redirect to original URL",
            description = "Redirects users to the original URL using a short code."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "302",
                    description = "Successfully redirected"),
            @ApiResponse(responseCode = "404",
                    description = "Short URL not found"),
            @ApiResponse(responseCode = "410",
                    description = "Short URL has expired")
    })
    public ResponseEntity<Void> redirectToOriginalUrl(

            @Parameter(
                    description = "The unique short code",
                    example = "gFGIMzf"
            )
            @PathVariable String shortCode,

            HttpServletRequest request) {

        // Find the shortened URL
        Url url = urlService.getUrlByShortCode(shortCode)
                .orElse(null);

        // Return 404 if URL does not exist
        if (url == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .build();
        }

        // Check expiration
        if (url.getExpiresAt() != null &&
                !url.getExpiresAt().isAfter(LocalDateTime.now())) {

            return ResponseEntity
                    .status(HttpStatus.GONE)
                    .build();
        }

        // Record click only for active URLs
        ClickEvent clickEvent = new ClickEvent(
                shortCode,
                LocalDateTime.now(),
                request.getRemoteAddr(),
                request.getHeader("User-Agent"),
                request.getHeader("Referer")
        );

        clickEventRepository.save(clickEvent);

        // Redirect to original URL
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(URI.create(url.getOriginalUrl()))
                .build();
    }
}
