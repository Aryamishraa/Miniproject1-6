package com.college.servlet;

import com.college.dao.StudentDAO;
import com.college.model.Student;
import com.college.util.PasswordUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final StudentDAO students = new StudentDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        if (req.getSession(false) != null && req.getSession(false).getAttribute("studentId") != null) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        } else {
            req.getServletContext().getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        try {
            Student s = students.findByEmail(email == null ? "" : email.trim());
            if (s == null || !PasswordUtil.verify(password == null ? "" : password, s.getPassword())) {
                req.setAttribute("error", "Invalid email or password.");
                req.getServletContext().getRequestDispatcher("/login.jsp").forward(req, resp);
                return;
            }
            HttpSession session = req.getSession();
            req.changeSessionId();
            session.setAttribute("studentId", s.getId());
            session.setAttribute("studentName", s.getName());
            session.setAttribute("role", s.getRole());
            session.setAttribute("csrfToken", java.util.UUID.randomUUID().toString());
            resp.sendRedirect(req.getContextPath() + ("ADMIN".equalsIgnoreCase(s.getRole()) ? "/admin/dashboard" : "/dashboard"));
        } catch (Exception e) {
            req.setAttribute("error", "Unable to sign in. Please try again.");
            req.getServletContext().getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }
}
