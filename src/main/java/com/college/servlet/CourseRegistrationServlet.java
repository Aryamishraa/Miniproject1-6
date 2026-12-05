package com.college.servlet;

import com.college.dao.RegistrationDAO;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/register-course")
public class CourseRegistrationServlet extends HttpServlet {
    private final RegistrationDAO registrations = new RegistrationDAO();
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
        try {
            int studentId = (Integer) session.getAttribute("studentId");
            int courseId = Integer.parseInt(req.getParameter("courseId"));
            RegistrationDAO.Result result = registrations.register(studentId, courseId);
            String message = switch (result) {
                case SUCCESS -> "success:Course registered successfully.";
                case ALREADY_REGISTERED -> "error:You are already registered for this course.";
                case COURSE_FULL -> "error:This course is full.";
                case INVALID_COURSE -> "error:Invalid course.";
                case DATABASE_ERROR -> "error:A database error occurred.";
            };
            session.setAttribute("flash", message);
            resp.sendRedirect(req.getContextPath() + "/courses");
        } catch (Exception e) {
            session.setAttribute("flash", "error:Invalid registration request.");
            resp.sendRedirect(req.getContextPath() + "/courses");
        }
    }
}
