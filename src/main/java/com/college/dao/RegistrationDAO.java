package com.college.dao;

import com.college.model.Registration;
import com.college.util.DBConnection;

import java.sql.*;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class RegistrationDAO {
    public enum Result { SUCCESS, ALREADY_REGISTERED, COURSE_FULL, INVALID_COURSE, DATABASE_ERROR }

    public boolean exists(int studentId, int courseId) throws SQLException {
        String sql = "SELECT 1 FROM registrations WHERE student_id=? AND course_id=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId); ps.setInt(2, courseId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public Result register(int studentId, int courseId) {
        Connection c = null;
        try {
            c = DBConnection.getConnection();
            c.setAutoCommit(false);
            try (PreparedStatement check = c.prepareStatement("SELECT id FROM courses WHERE id=? FOR UPDATE");
                 PreparedStatement dup = c.prepareStatement("SELECT 1 FROM registrations WHERE student_id=? AND course_id=?");
                 PreparedStatement seat = c.prepareStatement("UPDATE courses SET available_seats=available_seats-1 WHERE id=? AND available_seats>0");
                 PreparedStatement insert = c.prepareStatement("INSERT INTO registrations(student_id,course_id) VALUES(?,?)")) {
                check.setInt(1, courseId);
                try (ResultSet rs = check.executeQuery()) { if (!rs.next()) { c.rollback(); return Result.INVALID_COURSE; } }
                dup.setInt(1, studentId); dup.setInt(2, courseId);
                try (ResultSet rs = dup.executeQuery()) { if (rs.next()) { c.rollback(); return Result.ALREADY_REGISTERED; } }
                seat.setInt(1, courseId);
                if (seat.executeUpdate() != 1) { c.rollback(); return Result.COURSE_FULL; }
                insert.setInt(1, studentId); insert.setInt(2, courseId);
                insert.executeUpdate();
                c.commit();
                return Result.SUCCESS;
            }
        } catch (SQLException e) {
            if (c != null) try { c.rollback(); } catch (SQLException ignored) {}
            return Result.DATABASE_ERROR;
        } finally {
            if (c != null) try { c.setAutoCommit(true); c.close(); } catch (SQLException ignored) {}
        }
    }

    public List<Registration> findByStudent(int studentId) throws SQLException {
        String sql = "SELECT r.*, NULL AS student_name, NULL AS student_email, c.name course_name, c.instructor, c.duration "
                + "FROM registrations r JOIN courses c ON c.id=r.course_id "
                + "WHERE r.student_id=? ORDER BY r.registration_date DESC";
        List<Registration> result = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) result.add(map(rs)); }
        }
        return result;
    }

    public List<Registration> findAll() throws SQLException {
        String sql = "SELECT r.*, s.name student_name, s.email student_email, c.name course_name, c.instructor, c.duration FROM registrations r JOIN students s ON s.id=r.student_id JOIN courses c ON c.id=r.course_id ORDER BY r.registration_date DESC";
        List<Registration> result = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) result.add(map(rs));
        }
        return result;
    }

    public int count() throws SQLException {
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM registrations")) {
            rs.next(); return rs.getInt(1);
        }
    }

    public int countByCourse(int courseId) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM registrations WHERE course_id=?")) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    private Registration map(ResultSet rs) throws SQLException {
        Registration r = new Registration();
        r.setId(rs.getInt("id")); r.setStudentId(rs.getInt("student_id")); r.setCourseId(rs.getInt("course_id"));
        r.setCourseName(rs.getString("course_name")); r.setInstructor(rs.getString("instructor")); r.setDuration(rs.getInt("duration"));
        r.setStudentName(rs.getString("student_name")); r.setStudentEmail(rs.getString("student_email"));
        Timestamp ts = rs.getTimestamp("registration_date");
        if (ts != null) r.setRegistrationDate(ts.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        return r;
    }
}
