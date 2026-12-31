
package com.urlshortener.repository;

import com.urlshortener.entity.Url;
import com.urlshortener.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface UrlRepository extends JpaRepository<Url, Long> {

    Optional<Url> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

    List<Url> findAllByUser(User user);

    Optional<Url> findByShortCodeAndUser(
            String shortCode,
            User user
    );

    // Fetch URLs together with their owners
    @Query("SELECT u FROM Url u JOIN FETCH u.user")
    List<Url> findAllWithUser();

    // Count active URLs (including URLs without expiration)
    @Query("""
            SELECT COUNT(u)
            FROM Url u
            WHERE u.expiresAt IS NULL
            OR u.expiresAt > CURRENT_TIMESTAMP
            """)
    long countActiveUrls();

    // Count expired URLs
    @Query("""
            SELECT COUNT(u)
            FROM Url u
            WHERE u.expiresAt IS NOT NULL
            AND u.expiresAt <= CURRENT_TIMESTAMP
            """)
    long countExpiredUrls();

    // Delete all URLs belonging to a user
    @Modifying
    @Query("DELETE FROM Url u WHERE u.user.id = :userId")
    int deleteAllByUserId(Long userId);
}
