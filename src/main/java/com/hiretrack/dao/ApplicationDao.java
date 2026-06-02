package com.hiretrack.dao;

import com.hiretrack.model.Application;
import com.hiretrack.model.ApplicationStatus;

import java.util.List;
import java.util.Optional;

public interface ApplicationDao {

    Application insert(Application application);

    Optional<Application> findById(long id);

    List<Application> findAll();

    List<Application> findByStatus(ApplicationStatus status);

    boolean updateStatus(long applicationId, ApplicationStatus status);

    /**
     * Atomically updates application.current_status and inserts status_log (audit).
     */
    void updateStatusWithAudit(long applicationId, ApplicationStatus status, String notes);

    boolean existsByApplicantAndJob(long applicantId, long jobId);
}
