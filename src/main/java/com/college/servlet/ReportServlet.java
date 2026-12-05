package com.college.servlet;

import com.college.dao.CourseDAO;
import com.college.dao.RegistrationDAO;
import com.college.model.Registration;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet({"/admin/students", "/admin/registrations", "/admin/reports"})
public class ReportServlet extends HttpServlet {
    private final com.college.dao.StudentDAO students = new com.college.dao.StudentDAO();
    private final RegistrationDAO registrations = new RegistrationDAO();
    private final CourseDAO courses = new CourseDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            switch (req.getServletPath()) {
                case "/admin/students" -> req.setAttribute("students", students.findAll());
                case "/admin/registrations" -> req.setAttribute("registrations", registrations.findAll());
                case "/admin/reports" -> {
                    java.util.List<Registration> all = registrations.findAll();
                    Map<String, Long> report = all.stream()
                        .collect(Collectors.groupingBy(Registration::getCourseName, Collectors.counting()));
                    req.setAttribute("courseReport", report);
                    req.setAttribute("totalCourses", courses.count());
                    req.setAttribute("totalRegistrations", all.size());
                }
            }
            String page = req.getServletPath().substring("/admin".length()) + ".jsp";
            req.getServletContext().getRequestDispatcher("/admin" + page).forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Unable to load report.");
            req.getServletContext().getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);
        }
    }
}
