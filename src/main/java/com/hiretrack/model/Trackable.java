package com.hiretrack.model;

import com.hiretrack.exception.ValidationException;

import java.util.List;

/**
 * Contract for entities that move through a hiring status workflow with history.
 */
public interface Trackable {

    void updateStatus(ApplicationStatus newStatus, String notes) throws ValidationException;

    List<StatusLog> getHistory();
}
