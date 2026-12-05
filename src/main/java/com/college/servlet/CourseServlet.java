package com.college.servlet;

import com.college.dao.CourseDAO;
import com.college.dao.RegistrationDAO;
import com.college.model.Course;
import com.college.model.Registration;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@WebServlet({"/dashboard", "/courses"})
public class CourseServlet extends HttpServlet {
    private final CourseDAO courses = new CourseDAO();
    private final RegistrationDAO registrations = new RegistrationDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            int studentId = (Integer) req.getSession().getAttribute("studentId");
            List<Course> all = courses.findAll();
            String search = Optional.ofNullable(req.getParameter("search")).orElse("").trim().toLowerCase(Locale.ROOT);
            String duration = Optional.ofNullable(req.getParameter("duration")).orElse("");
            boolean availableOnly = "true".equals(req.getParameter("available"));
            String sort = Optional.ofNullable(req.getParameter("sort")).orElse("name");

            List<Course> filtered = all.stream()
                .filter(c -> search.isEmpty() || c.getName().toLowerCase(Locale.ROOT).contains(search)
                    || Optional.ofNullable(c.getInstructor()).orElse("").toLowerCase(Locale.ROOT).contains(search))
                .filter(c -> duration.isEmpty() || c.getDuration() == Integer.parseInt(duration))
                .filter(c -> !availableOnly || c.getAvailableSeats() > 0)
                .collect(Collectors.toList());
            if ("duration".equals(sort)) filtered.sort(Comparator.comparingInt(Course::getDuration));
            else if ("seats".equals(sort)) filtered.sort(Comparator.comparingInt(Course::getAvailableSeats).reversed());
            else filtered.sort(Comparator.comparing(Course::getName));

            List<Registration> studentRegistrations = registrations.findByStudent(studentId);
            Set<Integer> registered = studentRegistrations.stream().map(r -> r.getCourseId()).collect(Collectors.toSet());
            req.setAttribute("courses", filtered);
            req.setAttribute("registeredCourseIds", registered);
            req.setAttribute("totalCourses", all.size());
            req.setAttribute("myCoursesCount", registered.size());
            req.setAttribute("availableCoursesCount", all.stream().filter(c -> c.getAvailableSeats() > 0).count());
            req.setAttribute("recentRegistrations", studentRegistrations.stream().limit(3).toList());
            String page = req.getServletPath().equals("/dashboard") ? "/student-dashboard.jsp" : "/courses.jsp";
            req.getServletContext().getRequestDispatcher(page).forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Unable to load courses.");
            req.getServletContext().getRequestDispatcher("/courses.jsp").forward(req, resp);
        }
    }
}
