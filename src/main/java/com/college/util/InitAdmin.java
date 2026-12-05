package com.college.util;

import java.sql.Connection;
import java.sql.PreparedStatement;

/** Initializes or updates the administrator account; see README.md for local usage. */
public class InitAdmin {
    public static void main(String[] args) throws Exception {
        if (args.length != 4) throw new IllegalArgumentException("Usage: name email password mobile");
        String name = args[0], email = args[1].trim().toLowerCase(), password = args[2], mobile = args[3];
        if (password.length() < 12) throw new IllegalArgumentException("Admin password must contain at least 12 characters");
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO students(name,email,password,mobile,role) VALUES(?,?,?,?, 'ADMIN') ON DUPLICATE KEY UPDATE name=VALUES(name), password=VALUES(password), mobile=VALUES(mobile), role='ADMIN'")) {
            ps.setString(1, name); ps.setString(2, email); ps.setString(3, PasswordUtil.hash(password)); ps.setString(4, mobile);
            ps.executeUpdate();
            System.out.println("Admin account initialized securely.");
        }
    }
}
