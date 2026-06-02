package com.hiretrack.service;

import com.hiretrack.dao.ApplicantDao;
import com.hiretrack.dao.impl.ApplicantDaoImpl;
import com.hiretrack.exception.ResourceNotFoundException;
import com.hiretrack.model.Applicant;
import com.hiretrack.util.Validator;

public class ApplicantService {

    private final ApplicantDao applicantDao;

    public ApplicantService() {
        this(new ApplicantDaoImpl());
    }

    public ApplicantService(ApplicantDao applicantDao) {
        this.applicantDao = applicantDao;
    }

    public Applicant addApplicant(String name, String email, String phone) {
        Validator.requireNonBlank(name, "Name");
        Validator.requireValidEmail(email);
        String trimmedEmail = email.trim().toLowerCase();
        applicantDao.findByEmail(trimmedEmail).ifPresent(a -> {
            throw new com.hiretrack.exception.ValidationException(
                    "Applicant already exists with email: " + trimmedEmail);
        });
        Applicant applicant = new Applicant(name.trim(), trimmedEmail,
                phone != null && !phone.isBlank() ? phone.trim() : null);
        return applicantDao.insert(applicant);
    }

    public Applicant getApplicant(long id) {
        Validator.requirePositiveId(id, "Applicant id");
        return applicantDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Applicant not found: " + id));
    }

    public java.util.List<Applicant> listApplicants() {
        return applicantDao.findAllOrderByName();
    }
}
