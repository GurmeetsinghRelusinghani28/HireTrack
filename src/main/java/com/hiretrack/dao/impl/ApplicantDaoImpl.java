package com.hiretrack.dao.impl;

import com.hiretrack.dao.ApplicantDao;
import com.hiretrack.exception.DatabaseException;
import com.hiretrack.model.Applicant;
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

public class ApplicantDaoImpl implements ApplicantDao {

    private static final String INSERT =
            "INSERT INTO applicant (name, email, phone) VALUES (?, ?, ?)";
    private static final String FIND_BY_ID =
            "SELECT id, name, email, phone, created_at FROM applicant WHERE id = ?";
    private static final String FIND_BY_EMAIL =
            "SELECT id, name, email, phone, created_at FROM applicant WHERE email = ?";
    private static final String FIND_ALL =
            "SELECT id, name, email, phone, created_at FROM applicant ORDER BY id";
    private static final String FIND_ALL_BY_NAME =
            "SELECT id, name, email, phone, created_at FROM applicant ORDER BY name";

    @Override
    public Applicant insert(Applicant applicant) {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, applicant.getName());
            ps.setString(2, applicant.getEmail());
            ps.setString(3, applicant.getPhone());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    applicant.setId(keys.getLong(1));
                }
            }
            return applicant;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert applicant", e);
        }
    }

    @Override
    public Optional<Applicant> findById(long id) {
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
            throw new DatabaseException("Failed to find applicant by id", e);
        }
    }

    @Override
    public Optional<Applicant> findByEmail(String email) {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_EMAIL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find applicant by email", e);
        }
    }

    @Override
    public List<Applicant> findAll() {
        return queryList(FIND_ALL);
    }

    @Override
    public List<Applicant> findAllOrderByName() {
        return queryList(FIND_ALL_BY_NAME);
    }

    private List<Applicant> queryList(String sql) {
        List<Applicant> list = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list applicants", e);
        }
    }

    private Applicant mapRow(ResultSet rs) throws SQLException {
        Applicant a = new Applicant();
        a.setId(rs.getLong("id"));
        a.setName(rs.getString("name"));
        a.setEmail(rs.getString("email"));
        a.setPhone(rs.getString("phone"));
        a.setCreatedAt(DateTimeUtil.toLocalDateTime(rs.getTimestamp("created_at")));
        return a;
    }
}
