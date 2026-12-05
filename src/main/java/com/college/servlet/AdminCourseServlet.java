package com.college.servlet;

import com.college.dao.CourseDAO;
import com.college.dao.RegistrationDAO;
import com.college.model.Course;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/courses")
public class AdminCourseServlet extends HttpServlet {
    private final CourseDAO courses = new CourseDAO();
    private final RegistrationDAO registrations = new RegistrationDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            String action = req.getParameter("action");
            if ("edit".equals(action)) {
                Course course = courses.findById(Integer.parseInt(req.getParameter("id")));
                if (course == null) { resp.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
                req.setAttribute("course", course);
                req.getServletContext().getRequestDispatcher("/admin/edit-course.jsp").forward(req, resp);
            } else if ("delete".equals(action)) {
                resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            } else if ("add".equals(action)) {
                req.getServletContext().getRequestDispatcher("/admin/add-course.jsp").forward(req, resp);
            } else {
                req.setAttribute("courses", courses.findAll());
                req.getServletContext().getRequestDispatcher("/admin/courses.jsp").forward(req, resp);
            }
        } catch (Exception e) { req.setAttribute("error", "Unable to process course request."); forwardCourses(req, resp); }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String action = req.getParameter("action");
        Course c = new Course();
        try {
            if ("delete".equals(action)) { delete(req, resp); return; }
            if (!"add".equals(action) && !"update".equals(action)) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            if ("update".equals(action)) c.setId(Integer.parseInt(req.getParameter("id")));
            c.setName(trim(req.getParameter("name")));
            c.setInstructor(trim(req.getParameter("instructor")));
            c.setDuration(Integer.parseInt(req.getParameter("duration")));
            c.setTotalSeats(Integer.parseInt(req.getParameter("totalSeats")));
            c.setAvailableSeats(Integer.parseInt(req.getParameter("availableSeats")));
            if (c.getName().isEmpty() || c.getInstructor().isEmpty() || c.getDuration() <= 0
                    || c.getTotalSeats() < 0 || c.getAvailableSeats() < 0) {
                throw new IllegalArgumentException("Please enter valid course details.");
            }
            if ("update".equals(action)) {
                Course existing = courses.findById(c.getId());
                if (existing == null) throw new IllegalArgumentException("Course not found.");
                int registered = registrations.countByCourse(c.getId());
                if (c.getTotalSeats() < registered) throw new IllegalArgumentException("Total seats cannot be lower than existing registrations.");
                c.setAvailableSeats(c.getTotalSeats() - registered);
                if (!courses.update(c)) throw new IllegalArgumentException("Course not found.");
            } else {
                if (c.getAvailableSeats() > c.getTotalSeats()) c.setAvailableSeats(c.getTotalSeats());
                if (!courses.create(c)) throw new IllegalStateException("Course was not created.");
            }
            req.getSession().setAttribute("flash", "success:Course saved successfully.");
            resp.sendRedirect(req.getContextPath() + "/admin/courses");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage() == null ? "Please enter valid course details." : e.getMessage());
            req.setAttribute("course", c);
            forwardForm(req, resp, action);
        } catch (Exception e) {
            req.setAttribute("error", "Unable to save course.");
            req.setAttribute("course", c);
            forwardForm(req, resp, action);
        }
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            boolean deleted = courses.delete(Integer.parseInt(req.getParameter("id")));
            req.getSession().setAttribute("flash", deleted ? "success:Course deleted." : "error:Course not found.");
        } catch (Exception e) { req.getSession().setAttribute("flash", "error:Unable to delete course."); }
        resp.sendRedirect(req.getContextPath() + "/admin/courses");
    }
    private void forwardForm(HttpServletRequest req, HttpServletResponse resp, String action) throws IOException, ServletException {
        String page = "update".equals(action) ? "/admin/edit-course.jsp" : "/admin/add-course.jsp";
        req.getServletContext().getRequestDispatcher(page).forward(req, resp);
    }
    private void forwardCourses(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            req.setAttribute("courses", courses.findAll());
        } catch (SQLException e) {
            throw new ServletException("Unable to load courses.", e);
        }
        req.getServletContext().getRequestDispatcher("/admin/courses.jsp").forward(req, resp);
    }
    private String trim(String v) { return v == null ? "" : v.trim(); }
}
