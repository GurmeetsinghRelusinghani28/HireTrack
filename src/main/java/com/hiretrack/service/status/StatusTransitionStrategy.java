package com.hiretrack.service.status;

import com.hiretrack.model.ApplicationStatus;

/**
 * Strategy pattern — validates whether a status change is allowed in the hiring pipeline.
 */
public interface StatusTransitionStrategy {

    void validate(ApplicationStatus from, ApplicationStatus to);
}
