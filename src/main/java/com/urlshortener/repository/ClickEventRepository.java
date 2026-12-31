package com.urlshortener.repository;

import com.urlshortener.entity.ClickEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> {

    List<ClickEvent> findByShortCode(String shortCode);

    long countByShortCode(String shortCode);

    @Query(value = "SELECT DATE(clicked_at), COUNT(*) " +
            "FROM click_events " +
            "WHERE short_code = :shortCode " +
            "GROUP BY DATE(clicked_at) " +
            "ORDER BY DATE(clicked_at)",
            nativeQuery = true)
    List<Object[]> getDailyClickStats(@Param("shortCode") String shortCode);
}