package com.hiretrack.dao;

import com.hiretrack.model.ApplicationStatus;
import com.hiretrack.model.StatusLog;

import java.util.List;

public interface StatusLogDao {

    StatusLog insert(long applicationId, ApplicationStatus status, String notes);

    List<StatusLog> findByApplicationId(long applicationId);
}
