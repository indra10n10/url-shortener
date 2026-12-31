
package com.urlshortener.service;

import com.urlshortener.repository.UrlRepository;
import com.urlshortener.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AdminStatisticsService {

    private final UserRepository userRepository;
    private final UrlRepository urlRepository;

    public AdminStatisticsService(
            UserRepository userRepository,
            UrlRepository urlRepository) {

        this.userRepository = userRepository;
        this.urlRepository = urlRepository;
    }

    public Map<String, Long> getStatistics() {

        Map<String, Long> statistics = new LinkedHashMap<>();

        statistics.put(
                "totalUsers",
                userRepository.count()
        );

        statistics.put(
                "totalUrls",
                urlRepository.count()
        );

        statistics.put(
                "activeUrls",
                urlRepository.countActiveUrls()
        );

        statistics.put(
                "expiredUrls",
                urlRepository.countExpiredUrls()
        );

        return statistics;
    }
}
