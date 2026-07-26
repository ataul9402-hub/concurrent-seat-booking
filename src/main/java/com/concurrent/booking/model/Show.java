package com.concurrent.booking.model;

import java.time.LocalDateTime;

public class Show {
    private int showId;
    private String title;
    private LocalDateTime showTime;

    public Show() {}

    public Show(int showId, String title, LocalDateTime showTime) {
        this.showId = showId;
        this.title = title;
        this.showTime = showTime;
    }

    public int getShowId() {
        return showId;
    }

    public void setShowId(int showId) {
        this.showId = showId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDateTime getShowTime() {
        return showTime;
    }

    public void setShowTime(LocalDateTime showTime) {
        this.showTime = showTime;
    }

    @Override
    public String toString() {
        return "Show{" +
                "showId=" + showId +
                ", title='" + title + '\'' +
                ", showTime=" + showTime +
                '}';
    }
}
