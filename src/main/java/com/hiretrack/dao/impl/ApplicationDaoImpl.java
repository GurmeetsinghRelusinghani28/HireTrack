package com.hiretrack.dao.impl;

import com.hiretrack.dao.ApplicationDao;
import com.hiretrack.exception.DatabaseException;
import com.hiretrack.model.Application;
import com.hiretrack.model.ApplicationStatus;
import com.hiretrack.util.DBConnection;
import com.hiretrack.util.DateTimeUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ApplicationDaoImpl implements ApplicationDao {

    private static final String INSERT =
            "INSERT INTO application (applicant_id, job_id, applied_date, current_status) VALUES (?, ?, ?, ?)";
    private static final String FIND_BY_ID = """
            SELECT a.id, a.applicant_id, a.job_id, a.applied_date, a.current_status, a.created_at,
                   ap.name AS applicant_name, j.title AS job_title, j.company AS company
            FROM application a
            JOIN applicant ap ON a.applicant_id = ap.id
            JOIN job j ON a.job_id = j.id
            WHERE a.id = ?
            """;
    private static final String FIND_ALL = """
            SELECT a.id, a.applicant_id, a.job_id, a.applied_date, a.current_status, a.created_at,
                   ap.name AS applicant_name, j.title AS job_title, j.company AS company
            FROM application a
            JOIN applicant ap ON a.applicant_id = ap.id
            JOIN job j ON a.job_id = j.id
            ORDER BY a.applied_date DESC, a.id DESC
            """;
    private static final String FIND_BY_STATUS = """
            SELECT a.id, a.applicant_id, a.job_id, a.applied_date, a.current_status, a.created_at,
                   ap.name AS applicant_name, j.title AS job_title, j.company AS company
            FROM application a
            JOIN applicant ap ON a.applicant_id = ap.id
            JOIN job j ON a.job_id = j.id
            WHERE a.current_status = ?
            ORDER BY a.applied_date DESC, a.id DESC
            """;
    private static final String UPDATE_STATUS =
            "UPDATE application SET current_status = ? WHERE id = ?";
    private static final String EXISTS =
            "SELECT 1 FROM application WHERE applicant_id = ? AND job_id = ? LIMIT 1";

    @Override
    public Application insert(Application application) {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, application.getApplicantId());
            ps.setLong(2, application.getJobId());
            ps.setDate(3, DateTimeUtil.toSqlDate(application.getAppliedDate()));
            ps.setString(4, application.getCurrentStatus().getLabel());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    application.setId(keys.getLong(1));
                }
            }
            return application;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert application", e);
        }
    }

    @Override
    public Optional<Application> findById(long id) {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find application by id", e);
        }
    }

    @Override
    public List<Application> findAll() {
        return queryList(FIND_ALL, null);
    }

    @Override
    public List<Application> findByStatus(ApplicationStatus status) {
        return queryList(FIND_BY_STATUS, status.getLabel());
    }

    @Override
    public boolean updateStatus(long applicationId, ApplicationStatus status) {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_STATUS)) {
            ps.setString(1, status.getLabel());
            ps.setLong(2, applicationId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update application status", e);
        }
    }

    @Override
    public void updateStatusWithAudit(long applicationId, ApplicationStatus status, String notes) {
        String insertLog = "INSERT INTO status_log (application_id, status, notes) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement update = conn.prepareStatement(UPDATE_STATUS);
                 PreparedStatement log = conn.prepareStatement(insertLog)) {
                update.setString(1, status.getLabel());
                update.setLong(2, applicationId);
                if (update.executeUpdate() == 0) {
                    throw new DatabaseException("Application not found for status update: " + applicationId);
                }
                log.setLong(1, applicationId);
                log.setString(2, status.getLabel());
                log.setString(3, notes);
                log.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new DatabaseException("Failed to update status with audit log", e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to open connection for status update", e);
        }
    }

    @Override
    public boolean existsByApplicantAndJob(long applicantId, long jobId) {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(EXISTS)) {
            ps.setLong(1, applicantId);
            ps.setLong(2, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to check duplicate application", e);
        }
    }

    private List<Application> queryList(String sql, String statusLabel) {
        List<Application> list = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (statusLabel != null) {
                ps.setString(1, statusLabel);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query applications", e);
        }
    }

    private Application mapRow(ResultSet rs) throws SQLException {
        Application app = new Application();
        app.setId(rs.getLong("id"));
        app.setApplicantId(rs.getLong("applicant_id"));
        app.setJobId(rs.getLong("job_id"));
        app.setAppliedDate(DateTimeUtil.toLocalDate(rs.getDate("applied_date")));
        app.setCurrentStatus(ApplicationStatus.fromLabel(rs.getString("current_status")));
        app.setCreatedAt(DateTimeUtil.toLocalDateTime(rs.getTimestamp("created_at")));
        app.setApplicantName(rs.getString("applicant_name"));
        app.setJobTitle(rs.getString("job_title"));
        app.setCompany(rs.getString("company"));
        return app;
    }
}
