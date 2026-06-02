package com.hiretrack.service.status;

import com.hiretrack.exception.ValidationException;
import com.hiretrack.model.ApplicationStatus;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public class DefaultStatusTransitionStrategy implements StatusTransitionStrategy {

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> ALLOWED = new EnumMap<>(ApplicationStatus.class);

    static {
        ALLOWED.put(ApplicationStatus.APPLIED, EnumSet.of(
                ApplicationStatus.SCREENING, ApplicationStatus.REJECTED));
        ALLOWED.put(ApplicationStatus.SCREENING, EnumSet.of(
                ApplicationStatus.INTERVIEW, ApplicationStatus.REJECTED));
        ALLOWED.put(ApplicationStatus.INTERVIEW, EnumSet.of(
                ApplicationStatus.OFFER, ApplicationStatus.REJECTED));
        ALLOWED.put(ApplicationStatus.OFFER, EnumSet.noneOf(ApplicationStatus.class));
        ALLOWED.put(ApplicationStatus.REJECTED, EnumSet.noneOf(ApplicationStatus.class));
    }

    @Override
    public void validate(ApplicationStatus from, ApplicationStatus to) {
        if (from == null || to == null) {
            throw new ValidationException("Current and new status are required");
        }
        if (from == to) {
            throw new ValidationException("Application is already in status: " + to.getLabel());
        }
        Set<ApplicationStatus> next = ALLOWED.getOrDefault(from, EnumSet.noneOf(ApplicationStatus.class));
        if (!next.contains(to)) {
            throw new ValidationException(String.format(
                    "Invalid transition: %s → %s. Allowed from %s: %s",
                    from.getLabel(), to.getLabel(), from.getLabel(), formatAllowed(next)));
        }
    }

    private static String formatAllowed(Set<ApplicationStatus> statuses) {
        if (statuses.isEmpty()) {
            return "(terminal state — no further transitions)";
        }
        StringBuilder sb = new StringBuilder();
        for (ApplicationStatus s : statuses) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(s.getLabel());
        }
        return sb.toString();
    }
}
