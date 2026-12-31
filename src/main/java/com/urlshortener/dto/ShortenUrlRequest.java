
package com.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class ShortenUrlRequest {

    @NotBlank(message = "Original URL cannot be empty")
    @Size(max = 2048, message = "URL is too long")
    @Pattern(
            regexp = "^(https?://).+",
            message = "URL must start with http:// or https://"
    )
    private String originalUrl;

    private LocalDateTime expiresAt;

    @Size(min = 3, max = 10,
            message = "Custom short code must be between 3 and 10 characters")
    @Pattern(
            regexp = "^[a-zA-Z0-9_-]+$",
            message = "Custom short code can contain only letters, numbers, hyphens and underscores"
    )
    private String customShortCode;

    public ShortenUrlRequest() {
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public String getCustomShortCode() {
        return customShortCode;
    }

    public void setCustomShortCode(String customShortCode) {
        this.customShortCode = customShortCode;
    }
}
