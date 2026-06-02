package com.hiretrack.dao;

import com.hiretrack.model.Job;

import java.util.List;
import java.util.Optional;

public interface JobDao {

    Job insert(Job job);

    Optional<Job> findById(long id);

    List<Job> findAll();

    boolean update(Job job);

    boolean deleteById(long id);
}
