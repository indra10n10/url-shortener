
package com.urlshortener.service;

import com.urlshortener.entity.User;
import com.urlshortener.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminRoleService {

    private final UserRepository userRepository;

    public AdminRoleService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User updateUserRole(Long userId, String newRole) {

        // Validate role
        if (newRole == null ||
                (!newRole.equals("ADMIN") &&
                        !newRole.equals("USER"))) {

            throw new IllegalArgumentException(
                    "Invalid role. Allowed roles are ADMIN and USER"
            );
        }

        // Find user
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        // Get current authenticated administrator
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String currentUsername = authentication.getName();

        // Prevent changing own role
        if (user.getUsername().equals(currentUsername)) {

            throw new IllegalArgumentException(
                    "You cannot change your own role"
            );
        }

        // Update role
        user.setRole(newRole);

        return userRepository.save(user);
    }
}
