package com.hiretrack.model;

import com.hiretrack.exception.ValidationException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Domain model for a job application. Implements {@link Trackable} for
 * polymorphic status workflow behavior (history held in memory until persisted).
 */
public class Application extends BaseEntity implements Trackable {

    private Long applicantId;
    private Long jobId;
    private LocalDate appliedDate;
    private ApplicationStatus currentStatus;
    private final List<StatusLog> history = new ArrayList<>();

    private String applicantName;
    private String jobTitle;
    private String company;

    public Application() {
    }

    public Long getApplicantId() {
        return applicantId;
    }

    public void setApplicantId(Long applicantId) {
        this.applicantId = applicantId;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public LocalDate getAppliedDate() {
        return appliedDate;
    }

    public void setAppliedDate(LocalDate appliedDate) {
        this.appliedDate = appliedDate;
    }

    public ApplicationStatus getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(ApplicationStatus currentStatus) {
        this.currentStatus = currentStatus;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public void setApplicantName(String applicantName) {
        this.applicantName = applicantName;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    @Override
    public void updateStatus(ApplicationStatus newStatus, String notes) throws ValidationException {
        if (newStatus == null) {
            throw new ValidationException("New status is required");
        }
        if (currentStatus == null) {
            currentStatus = newStatus;
        } else if (currentStatus == newStatus) {
            throw new ValidationException("Application is already in status: " + newStatus.getLabel());
        }
        currentStatus = newStatus;

        StatusLog log = new StatusLog();
        log.setApplicationId(getId());
        log.setStatus(newStatus);
        log.setNotes(notes);
        history.add(log);
    }

    @Override
    public List<StatusLog> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public void setHistory(List<StatusLog> logs) {
        history.clear();
        if (logs != null) {
            history.addAll(logs);
        }
    }

    @Override
    public String toString() {
        return String.format("[%d] %s → %s @ %s | %s on %s",
                getId(),
                applicantName != null ? applicantName : "Applicant#" + applicantId,
                jobTitle != null ? jobTitle : "Job#" + jobId,
                company != null ? company : "—",
                currentStatus != null ? currentStatus.getLabel() : "?",
                appliedDate);
    }
}
