package com.college.servlet;

import com.college.dao.CourseDAO;
import com.college.dao.RegistrationDAO;
import com.college.dao.StudentDAO;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;
import java.io.IOException;

@WebServlet("/admin/dashboard")
public class AdminServlet extends HttpServlet {
    private final StudentDAO students = new StudentDAO();
    private final CourseDAO courses = new CourseDAO();
    private final RegistrationDAO registrations = new RegistrationDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            req.setAttribute("studentCount", students.count());
            req.setAttribute("courseCount", courses.count());
            req.setAttribute("registrationCount", registrations.count());
            req.setAttribute("availableCourseCount", courses.countAvailable());
            req.getServletContext().getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Unable to load dashboard.");
            req.getServletContext().getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);
        }
    }
}
