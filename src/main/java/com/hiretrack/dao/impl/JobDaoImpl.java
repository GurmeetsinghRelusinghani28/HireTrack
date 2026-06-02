package com.hiretrack.dao.impl;

import com.hiretrack.dao.JobDao;
import com.hiretrack.exception.DatabaseException;
import com.hiretrack.model.Job;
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

public class JobDaoImpl implements JobDao {

    private static final String INSERT =
            "INSERT INTO job (title, company, location, status_type) VALUES (?, ?, ?, ?)";
    private static final String FIND_BY_ID =
            "SELECT id, title, company, location, status_type, created_at FROM job WHERE id = ?";
    private static final String FIND_ALL =
            "SELECT id, title, company, location, status_type, created_at FROM job ORDER BY id";
    private static final String UPDATE =
            "UPDATE job SET title = ?, company = ?, location = ?, status_type = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM job WHERE id = ?";

    @Override
    public Job insert(Job job) {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, job.getTitle());
            ps.setString(2, job.getCompany());
            ps.setString(3, job.getLocation());
            ps.setString(4, job.getStatusType() != null ? job.getStatusType() : "OPEN");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    job.setId(keys.getLong(1));
                }
            }
            return job;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert job", e);
        }
    }

    @Override
    public Optional<Job> findById(long id) {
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
            throw new DatabaseException("Failed to find job by id", e);
        }
    }

    @Override
    public List<Job> findAll() {
        List<Job> list = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list jobs", e);
        }
    }

    @Override
    public boolean update(Job job) {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, job.getTitle());
            ps.setString(2, job.getCompany());
            ps.setString(3, job.getLocation());
            ps.setString(4, job.getStatusType());
            ps.setLong(5, job.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update job", e);
        }
    }

    @Override
    public boolean deleteById(long id) {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete job", e);
        }
    }

    private Job mapRow(ResultSet rs) throws SQLException {
        Job job = new Job();
        job.setId(rs.getLong("id"));
        job.setTitle(rs.getString("title"));
        job.setCompany(rs.getString("company"));
        job.setLocation(rs.getString("location"));
        job.setStatusType(rs.getString("status_type"));
        job.setCreatedAt(DateTimeUtil.toLocalDateTime(rs.getTimestamp("created_at")));
        return job;
    }
}
