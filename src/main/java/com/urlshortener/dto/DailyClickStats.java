package com.urlshortener.dto;

import java.time.LocalDate;

public class DailyClickStats {

    private LocalDate date;
    private long clicks;

    public DailyClickStats(LocalDate date, long clicks) {
        this.date = date;
        this.clicks = clicks;
    }

    public LocalDate getDate() {
        return date;
    }

    public long getClicks() {
        return clicks;
    }
}