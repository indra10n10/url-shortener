
package com.urlshortener.controller;

import com.urlshortener.dto.UserResponse;
import com.urlshortener.dto.UrlResponse;
import com.urlshortener.dto.UpdateUserRoleRequest;

import com.urlshortener.repository.UserRepository;
import com.urlshortener.repository.UrlRepository;

import com.urlshortener.service.AdminStatisticsService;
import com.urlshortener.service.AdminUserService;
import com.urlshortener.service.AdminRoleService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin Management",
        description = "Administrator APIs for managing users and URLs")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final UserRepository userRepository;
    private final UrlRepository urlRepository;
    private final AdminStatisticsService adminStatisticsService;
    private final AdminUserService adminUserService;
    private final AdminRoleService adminRoleService;

    public AdminController(
            UserRepository userRepository,
            UrlRepository urlRepository,
            AdminStatisticsService adminStatisticsService,
            AdminUserService adminUserService,
            AdminRoleService adminRoleService
    ) {
        this.userRepository = userRepository;
        this.urlRepository = urlRepository;
        this.adminStatisticsService = adminStatisticsService;
        this.adminUserService = adminUserService;
        this.adminRoleService = adminRoleService;
    }

    // Admin dashboard
    @GetMapping("/dashboard")
    public Map<String, String> adminDashboard() {

        return Map.of(
                "message", "Welcome to Admin Dashboard",
                "access", "ADMIN"
        );
    }

    // Get all registered users
    @GetMapping("/users")
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(user -> new UserResponse(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getRole()
                ))
                .toList();
    }


    // Get individual user by ID (Admin only)
    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUserById(
            @PathVariable Long id
    ) {

        var user = userRepository.findById(id);

        if (user.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "message", "User not found"
                    ));
        }

        var foundUser = user.get();

        UserResponse response = new UserResponse(
                foundUser.getId(),
                foundUser.getUsername(),
                foundUser.getEmail(),
                foundUser.getRole()
        );

        return ResponseEntity.ok(response);
    }

    // Get all shortened URLs
    @GetMapping("/urls")
    public List<UrlResponse> getAllUrls() {

        return urlRepository.findAllWithUser()
                .stream()
                .map(url -> new UrlResponse(
                        url.getId(),
                        url.getOriginalUrl(),
                        url.getShortCode(),
                        url.getCreatedAt(),
                        url.getExpiresAt(),
                        url.getUser().getUsername()
                ))
                .toList();
    }

    // Delete a shortened URL (Admin only)
    @DeleteMapping("/urls/{id}")
    public ResponseEntity<Map<String, String>> deleteUrl(
            @PathVariable Long id
    ) {

        if (!urlRepository.existsById(id)) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "message", "URL not found"
                    ));
        }

        urlRepository.deleteById(id);

        return ResponseEntity.ok(
                Map.of(
                        "message", "URL deleted successfully",
                        "id", id.toString()
                )
        );
    }

    // Get system statistics (Admin only)
    @GetMapping("/statistics")
    public Map<String, Long> getStatistics() {

        return adminStatisticsService.getStatistics();
    }

    // Delete a user and associated URLs (Admin only)
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(
            @PathVariable Long id
    ) {

        try {

            boolean deleted = adminUserService.deleteUser(id);

            if (!deleted) {
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(Map.of(
                                "message", "User not found"
                        ));
            }

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "User and associated URLs deleted successfully",
                            "id",
                            id.toString()
                    )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "message", e.getMessage()
                    ));
        }
    }

    // Update user role (Admin only)
    @PutMapping("/users/{id}/role")
    public ResponseEntity<Map<String, String>> updateUserRole(
            @PathVariable Long id,
            @RequestBody UpdateUserRoleRequest request
    ) {

        try {

            var updatedUser = adminRoleService.updateUserRole(
                    id,
                    request.role()
            );

            return ResponseEntity.ok(
                    Map.of(
                            "message", "User role updated successfully",
                            "username", updatedUser.getUsername(),
                            "role", updatedUser.getRole()
                    )
            );

        } catch (IllegalArgumentException e) {

            String message = e.getMessage();

            HttpStatus status = "User not found".equals(message)
                    ? HttpStatus.NOT_FOUND
                    : HttpStatus.BAD_REQUEST;

            return ResponseEntity
                    .status(status)
                    .body(Map.of(
                            "message", message
                    ));
        }
    }
}
