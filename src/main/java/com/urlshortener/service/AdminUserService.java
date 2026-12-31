
package com.urlshortener.service;

import com.urlshortener.entity.User;
import com.urlshortener.repository.UserRepository;
import com.urlshortener.repository.UrlRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminUserService {

    private final UserRepository userRepository;
    private final UrlRepository urlRepository;

    public AdminUserService(
            UserRepository userRepository,
            UrlRepository urlRepository) {

        this.userRepository = userRepository;
        this.urlRepository = urlRepository;
    }

    @Transactional
    public boolean deleteUser(Long userId) {

        // Find user
        User user = userRepository.findById(userId)
                .orElse(null);

        if (user == null) {
            return false;
        }

        // Get currently authenticated administrator
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String currentUsername = authentication.getName();

        // Prevent administrator from deleting their own account
        if (user.getUsername().equals(currentUsername)) {
            throw new IllegalArgumentException(
                    "You cannot delete your own account"
            );
        }

        // Delete user's URLs first
        urlRepository.deleteAllByUserId(userId);

        // Delete user
        userRepository.delete(user);

        return true;
    }
}
