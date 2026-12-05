package com.college.servlet;

import com.college.dao.StudentDAO;
import com.college.model.Student;
import com.college.util.PasswordUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;
import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private final StudentDAO students = new StudentDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        req.getServletContext().getRequestDispatcher("/register.jsp").forward(req, resp);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String name = trim(req.getParameter("name"));
        String email = trim(req.getParameter("email")).toLowerCase();
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirmPassword");
        String mobile = trim(req.getParameter("mobile"));
        if (name.isEmpty() || email.isEmpty() || password == null || password.isEmpty()) {
            req.setAttribute("error", "All required fields must be completed."); forward(req, resp); return;
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$") || !mobile.matches("\\d{10,15}")) {
            req.setAttribute("error", "Enter a valid email and 10-15 digit mobile number."); forward(req, resp); return;
        }
        if (!password.equals(confirm)) { req.setAttribute("error", "Passwords do not match."); forward(req, resp); return; }
        if (password.length() < 8) { req.setAttribute("error", "Password must contain at least 8 characters."); forward(req, resp); return; }
        try {
            if (students.emailExists(email)) { req.setAttribute("error", "An account with this email already exists."); forward(req, resp); return; }
            Student s = new Student();
            s.setName(name); s.setEmail(email); s.setPassword(PasswordUtil.hash(password)); s.setMobile(mobile); s.setRole("STUDENT");
            if (students.create(s)) { req.setAttribute("success", "Account created successfully. Please sign in."); forward(req, resp); }
            else { req.setAttribute("error", "Could not create account."); forward(req, resp); }
        } catch (Exception e) { req.setAttribute("error", "Could not create account. Please try again."); forward(req, resp); }
    }
    private String trim(String value) { return value == null ? "" : value.trim(); }
    private void forward(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        req.getServletContext().getRequestDispatcher("/register.jsp").forward(req, resp);
    }
}
