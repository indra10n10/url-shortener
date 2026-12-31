
package com.urlshortener.controller;

import java.util.List;

import com.urlshortener.dto.ShortenUrlRequest;
import com.urlshortener.dto.ShortenUrlResponse;
import com.urlshortener.dto.UpdateUrlRequest;
import com.urlshortener.entity.Url;
import com.urlshortener.service.UrlService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/urls")
@Tag(name = "URL Management",
        description = "APIs for managing shortened URLs")
@SecurityRequirement(name = "bearerAuth")
public class UrlController  {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @PostMapping("/shorten")
    @Operation(summary = "Shorten a URL")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "URL successfully shortened",
                    content = @Content(
                            schema = @Schema(implementation = ShortenUrlResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Invalid URL provided"),
            @ApiResponse(responseCode = "409", description = "Custom short code already exists")
    })
    public ResponseEntity<ShortenUrlResponse> shortenUrl(
            @Valid @RequestBody ShortenUrlRequest request) {

        Url shortenedUrl = urlService.shortenUrl(
                request.getOriginalUrl(),
                request.getExpiresAt(),
                request.getCustomShortCode()
        );

        String shortUrl = "http://localhost:8080/"
                + shortenedUrl.getShortCode();

        ShortenUrlResponse response = new ShortenUrlResponse(
                shortenedUrl.getShortCode(),
                shortUrl,
                shortenedUrl.getOriginalUrl(),
                shortenedUrl.getCreatedAt()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(
            IllegalArgumentException exception) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(exception.getMessage());
    }

    // Get only the authenticated user's URLs
    @GetMapping
    @Operation(summary = "Get current user's URLs")
    public ResponseEntity<List<Url>> getAllUrls() {

        return ResponseEntity.ok(urlService.getAllUrls());
    }

    // Get URL only if it belongs to current user
    @GetMapping("/{shortCode}")
    @Operation(summary = "Get an owned URL by short code")
    public ResponseEntity<Url> getUrlByShortCode(
            @PathVariable String shortCode) {

        return urlService.getOwnedUrl(shortCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Update only owned URLs
    @PutMapping("/{shortCode}")
    @Operation(summary = "Update an owned URL")
    public ResponseEntity<Url> updateUrl(
            @PathVariable String shortCode,
            @Valid @RequestBody UpdateUrlRequest request) {

        return urlService.updateUrl(
                        shortCode,
                        request.getOriginalUrl(),
                        request.getExpiresAt()
                )
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Delete only owned URLs
    @DeleteMapping("/{shortCode}")
    @Operation(summary = "Delete an owned URL")
    public ResponseEntity<Void> deleteUrl(
            @PathVariable String shortCode) {

        boolean deleted = urlService.deleteUrl(shortCode);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
