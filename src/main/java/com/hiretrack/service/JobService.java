package com.hiretrack.service;

import com.hiretrack.dao.JobDao;
import com.hiretrack.dao.impl.JobDaoImpl;
import com.hiretrack.exception.ResourceNotFoundException;
import com.hiretrack.exception.ValidationException;
import com.hiretrack.model.Job;
import com.hiretrack.util.Validator;

import java.util.List;
import java.util.Set;

public class JobService {

    private static final Set<String> VALID_JOB_STATUS = Set.of("OPEN", "CLOSED", "ON_HOLD");

    private final JobDao jobDao;

    public JobService() {
        this(new JobDaoImpl());
    }

    public JobService(JobDao jobDao) {
        this.jobDao = jobDao;
    }

    public Job addJob(String title, String company, String location, String statusType) {
        Validator.requireNonBlank(title, "Title");
        Validator.requireNonBlank(company, "Company");
        String status = normalizeJobStatus(statusType);
        Job job = new Job(title.trim(), company.trim(),
                location != null ? location.trim() : null, status);
        return jobDao.insert(job);
    }

    public List<Job> listJobs() {
        return jobDao.findAll();
    }

    public Job getJob(long id) {
        return jobDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + id));
    }

    public Job updateJob(long id, String title, String company, String location, String statusType) {
        Job job = getJob(id);
        if (title != null && !title.isBlank()) {
            job.setTitle(title.trim());
        }
        if (company != null && !company.isBlank()) {
            job.setCompany(company.trim());
        }
        if (location != null) {
            job.setLocation(location.isBlank() ? null : location.trim());
        }
        if (statusType != null && !statusType.isBlank()) {
            job.setStatusType(normalizeJobStatus(statusType));
        }
        if (!jobDao.update(job)) {
            throw new ResourceNotFoundException("Job not found: " + id);
        }
        return job;
    }

    public void deleteJob(long id) {
        Validator.requirePositiveId(id, "Job id");
        if (!jobDao.deleteById(id)) {
            throw new ResourceNotFoundException("Job not found: " + id);
        }
    }

    private String normalizeJobStatus(String statusType) {
        String status = statusType == null || statusType.isBlank() ? "OPEN" : statusType.trim().toUpperCase();
        if (!VALID_JOB_STATUS.contains(status)) {
            throw new ValidationException("Invalid job status_type. Allowed: OPEN, CLOSED, ON_HOLD");
        }
        return status;
    }
}
