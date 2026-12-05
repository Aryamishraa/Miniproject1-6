package com.college.servlet;

import com.college.dao.RegistrationDAO;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;
import java.io.IOException;

@WebServlet("/my-courses")
public class MyCoursesServlet extends HttpServlet {
    private final RegistrationDAO registrations = new RegistrationDAO();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            int studentId = (Integer) req.getSession().getAttribute("studentId");
            req.setAttribute("registrations", registrations.findByStudent(studentId));
            req.getServletContext().getRequestDispatcher("/mycourses.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Unable to load your courses.");
            req.getServletContext().getRequestDispatcher("/mycourses.jsp").forward(req, resp);
        }
    }
}
