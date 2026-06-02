package com.hiretrack.dao;

import com.hiretrack.model.Applicant;

import java.util.List;
import java.util.Optional;

public interface ApplicantDao {

    Applicant insert(Applicant applicant);

    Optional<Applicant> findById(long id);

    Optional<Applicant> findByEmail(String email);

    List<Applicant> findAll();

    List<Applicant> findAllOrderByName();
}
