package com.hiretrack.model;

import com.hiretrack.exception.ValidationException;

import java.util.Arrays;
import java.util.Optional;

public enum ApplicationStatus {
    APPLIED("Applied"),
    SCREENING("Screening"),
    INTERVIEW("Interview"),
    OFFER("Offer"),
    REJECTED("Rejected");

    private final String label;

    ApplicationStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static ApplicationStatus fromLabel(String label) {
        if (label == null || label.isBlank()) {
            throw new ValidationException("Status must not be blank");
        }
        String normalized = label.trim();
        for (ApplicationStatus status : values()) {
            if (status.label.equalsIgnoreCase(normalized)) {
                return status;
            }
        }
        throw new ValidationException("Invalid status: " + label
                + ". Allowed: Applied, Screening, Interview, Offer, Rejected");
    }

    public static Optional<ApplicationStatus> tryFromLabel(String label) {
        try {
            return Optional.of(fromLabel(label));
        } catch (ValidationException e) {
            return Optional.empty();
        }
    }

    public static String allowedValues() {
        return Arrays.stream(values())
                .map(ApplicationStatus::getLabel)
                .reduce((a, b) -> a + ", " + b)
                .orElse("");
    }
}
