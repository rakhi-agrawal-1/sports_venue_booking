package com.sportsvenue.booking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class AvailabilityRequest {

    @NotBlank(message = "Sport code is required")
    private String sportCode;

    @NotNull(message = "Start time is required")
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    private LocalDateTime endTime;

    public AvailabilityRequest() {}

    public AvailabilityRequest(String sportCode, LocalDateTime startTime, LocalDateTime endTime) {
        this.sportCode = sportCode;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public String getSportCode() { return sportCode; }
    public void setSportCode(String sportCode) { this.sportCode = sportCode; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
}