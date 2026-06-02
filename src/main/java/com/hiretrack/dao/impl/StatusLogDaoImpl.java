package com.hiretrack.dao.impl;

import com.hiretrack.dao.StatusLogDao;
import com.hiretrack.exception.DatabaseException;
import com.hiretrack.model.ApplicationStatus;
import com.hiretrack.model.StatusLog;
import com.hiretrack.util.DBConnection;
import com.hiretrack.util.DateTimeUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class StatusLogDaoImpl implements StatusLogDao {

    private static final String INSERT =
            "INSERT INTO status_log (application_id, status, notes) VALUES (?, ?, ?)";
    private static final String FIND_BY_APPLICATION = """
            SELECT id, application_id, status, changed_at, notes
            FROM status_log
            WHERE application_id = ?
            ORDER BY changed_at ASC, id ASC
            """;

    @Override
    public StatusLog insert(long applicationId, ApplicationStatus status, String notes) {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, applicationId);
            ps.setString(2, status.getLabel());
            ps.setString(3, notes);
            ps.executeUpdate();
            StatusLog log = new StatusLog();
            log.setApplicationId(applicationId);
            log.setStatus(status);
            log.setNotes(notes);
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    log.setId(keys.getLong(1));
                }
            }
            return log;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert status log", e);
        }
    }

    @Override
    public List<StatusLog> findByApplicationId(long applicationId) {
        List<StatusLog> list = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_APPLICATION)) {
            ps.setLong(1, applicationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load status history", e);
        }
    }

    private StatusLog mapRow(ResultSet rs) throws SQLException {
        StatusLog log = new StatusLog();
        log.setId(rs.getLong("id"));
        log.setApplicationId(rs.getLong("application_id"));
        log.setStatus(ApplicationStatus.fromLabel(rs.getString("status")));
        log.setChangedAt(DateTimeUtil.toLocalDateTime(rs.getTimestamp("changed_at")));
        log.setNotes(rs.getString("notes"));
        return log;
    }
}
