package com.college.servlet;

import com.college.dao.CourseDAO;
import com.college.model.Course;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/api/seats")
public class SeatAvailabilityServlet extends HttpServlet {
    private final CourseDAO courses = new CourseDAO();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        try {
            int id = Integer.parseInt(req.getParameter("courseId"));
            Course c = courses.findById(id);
            if (c == null) { resp.getWriter().write("{\"courseId\":"+id+",\"availableSeats\":0,\"registrationAvailable\":false}"); return; }
            resp.getWriter().write("{\"courseId\":"+c.getId()+",\"availableSeats\":"+c.getAvailableSeats()+",\"registrationAvailable\":"+ (c.getAvailableSeats() > 0)+"}");
        } catch (Exception e) {
            resp.setStatus(400);
            resp.getWriter().write("{\"courseId\":0,\"availableSeats\":0,\"registrationAvailable\":false}");
        }
    }
}
