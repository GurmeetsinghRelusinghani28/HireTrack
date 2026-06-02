package com.hiretrack.model;

import java.time.LocalDateTime;

public class StatusLog extends BaseEntity {

    private Long applicationId;
    private ApplicationStatus status;
    private LocalDateTime changedAt;
    private String notes;

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return String.format("  %s @ %s%s",
                status != null ? status.getLabel() : "?",
                changedAt,
                notes != null && !notes.isBlank() ? " — " + notes : "");
    }
}
