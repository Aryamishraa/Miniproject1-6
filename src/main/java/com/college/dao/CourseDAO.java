package com.college.dao;

import com.college.model.Course;
import com.college.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {
    public List<Course> findAll() throws SQLException {
        List<Course> courses = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM courses ORDER BY name")) {
            while (rs.next()) courses.add(map(rs));
        }
        return courses;
    }

    public Course findById(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM courses WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public boolean create(Course course) throws SQLException {
        String sql = "INSERT INTO courses(name,instructor,duration,total_seats,available_seats) VALUES(?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, course.getName()); ps.setString(2, course.getInstructor());
            ps.setInt(3, course.getDuration()); ps.setInt(4, course.getTotalSeats()); ps.setInt(5, course.getAvailableSeats());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean update(Course course) throws SQLException {
        String sql = "UPDATE courses SET name=?, instructor=?, duration=?, total_seats=?, available_seats=? WHERE id=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, course.getName()); ps.setString(2, course.getInstructor());
            ps.setInt(3, course.getDuration()); ps.setInt(4, course.getTotalSeats());
            ps.setInt(5, course.getAvailableSeats()); ps.setInt(6, course.getId());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM courses WHERE id=?")) {
            ps.setInt(1, id); return ps.executeUpdate() == 1;
        }
    }

    public int count() throws SQLException {
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM courses")) {
            rs.next(); return rs.getInt(1);
        }
    }

    public int countAvailable() throws SQLException {
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM courses WHERE available_seats > 0")) {
            rs.next(); return rs.getInt(1);
        }
    }

    private Course map(ResultSet rs) throws SQLException {
        Course c = new Course();
        c.setId(rs.getInt("id")); c.setName(rs.getString("name")); c.setInstructor(rs.getString("instructor"));
        c.setDuration(rs.getInt("duration")); c.setTotalSeats(rs.getInt("total_seats")); c.setAvailableSeats(rs.getInt("available_seats"));
        return c;
    }
}
