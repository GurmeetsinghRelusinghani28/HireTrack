package com.hiretrack.service;

import com.hiretrack.dao.ApplicationDao;
import com.hiretrack.dao.StatusLogDao;
import com.hiretrack.dao.impl.ApplicationDaoImpl;
import com.hiretrack.dao.impl.StatusLogDaoImpl;
import com.hiretrack.exception.ResourceNotFoundException;
import com.hiretrack.exception.ValidationException;
import com.hiretrack.model.Application;
import com.hiretrack.model.ApplicationStatus;
import com.hiretrack.model.StatusLog;
import com.hiretrack.model.Trackable;
import com.hiretrack.service.status.DefaultStatusTransitionStrategy;
import com.hiretrack.service.status.StatusTransitionStrategy;
import com.hiretrack.util.Validator;

import java.time.LocalDate;
import java.util.List;

public class ApplicationService {

    private final ApplicationDao applicationDao;
    private final StatusLogDao statusLogDao;
    private final JobService jobService;
    private final ApplicantService applicantService;
    private final StatusTransitionStrategy transitionStrategy;

    public ApplicationService() {
        this(new ApplicationDaoImpl(), new StatusLogDaoImpl(), new JobService(), new ApplicantService(),
                new DefaultStatusTransitionStrategy());
    }

    public ApplicationService(ApplicationDao applicationDao, StatusLogDao statusLogDao,
                              JobService jobService, ApplicantService applicantService,
                              StatusTransitionStrategy transitionStrategy) {
        this.applicationDao = applicationDao;
        this.statusLogDao = statusLogDao;
        this.jobService = jobService;
        this.applicantService = applicantService;
        this.transitionStrategy = transitionStrategy;
    }

    public Application applyForJob(long applicantId, long jobId, LocalDate appliedDate) {
        Validator.requirePositiveId(applicantId, "Applicant id");
        Validator.requirePositiveId(jobId, "Job id");
        applicantService.getApplicant(applicantId);
        jobService.getJob(jobId);
        if (applicationDao.existsByApplicantAndJob(applicantId, jobId)) {
            throw new ValidationException("Applicant has already applied for this job");
        }
        LocalDate date = appliedDate != null ? appliedDate : LocalDate.now();

        Application application = new Application();
        application.setApplicantId(applicantId);
        application.setJobId(jobId);
        application.setAppliedDate(date);
        application.setCurrentStatus(ApplicationStatus.APPLIED);
        applicationDao.insert(application);

        statusLogDao.insert(application.getId(), ApplicationStatus.APPLIED,
                "Application submitted");
        return getApplication(application.getId());
    }

    public List<Application> listApplications() {
        return applicationDao.findAll();
    }

    public List<Application> filterByStatus(String statusLabel) {
        ApplicationStatus status = ApplicationStatus.fromLabel(statusLabel);
        return applicationDao.findByStatus(status);
    }

    public Application getApplication(long id) {
        Validator.requirePositiveId(id, "Application id");
        Application app = applicationDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));
        app.setHistory(statusLogDao.findByApplicationId(id));
        return app;
    }

    public Application updateStatus(long applicationId, String newStatusLabel, String notes) {
        Application application = getApplication(applicationId);
        ApplicationStatus from = application.getCurrentStatus();
        ApplicationStatus to = ApplicationStatus.fromLabel(newStatusLabel);

        transitionStrategy.validate(from, to);

        // Polymorphism: domain object participates in status workflow
        applyTrackableUpdate(application, to, notes);

        applicationDao.updateStatusWithAudit(applicationId, to, notes);
        return getApplication(applicationId);
    }

    public List<StatusLog> getStatusHistory(long applicationId) {
        getApplication(applicationId);
        return statusLogDao.findByApplicationId(applicationId);
    }

    private void applyTrackableUpdate(Trackable trackable, ApplicationStatus to, String notes) {
        if (trackable instanceof Application app) {
            app.updateStatus(to, notes);
        }
    }
}
