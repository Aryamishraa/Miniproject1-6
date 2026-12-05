package com.college.dao;

import com.college.model.Student;
import com.college.util.DBConnection;

import java.sql.*;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM students WHERE email = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public boolean create(Student s) throws SQLException {
        String sql = "INSERT INTO students(name,email,password,mobile,role) VALUES(?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getName()); ps.setString(2, s.getEmail()); ps.setString(3, s.getPassword());
            ps.setString(4, s.getMobile()); ps.setString(5, s.getRole() == null ? "STUDENT" : s.getRole());
            return ps.executeUpdate() == 1;
        }
    }

    public Student findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM students WHERE email = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public int count() throws SQLException {
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM students")) {
            rs.next(); return rs.getInt(1);
        }
    }

    public List<Student> findAll() throws SQLException {
        List<Student> result = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM students ORDER BY created_at DESC")) {
            while (rs.next()) result.add(map(rs));
        }
        return result;
    }

    private Student map(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id")); s.setName(rs.getString("name")); s.setEmail(rs.getString("email"));
        s.setPassword(rs.getString("password")); s.setMobile(rs.getString("mobile")); s.setRole(rs.getString("role"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) s.setCreatedAt(ts.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        return s;
    }
}
