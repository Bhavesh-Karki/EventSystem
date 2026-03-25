package com.event.servlet;

import com.event.dao.EventDAO;
import com.event.model.Event;
import com.event.model.Registration;
import com.event.model.Student;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/studentDashboard")
public class StudentDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);

        if (session == null) {
            resp.sendRedirect("login.jsp");
            return;
        }

        Student student = (Student) session.getAttribute("student");

        if (student == null) {
            resp.sendRedirect("login.jsp");
            return;
        }

        EventDAO dao = new EventDAO();

        // Load events
        List<Event> events = dao.getAllEvents();
        req.setAttribute("events", events);

        // Load bookings
        List<Registration> bookings =
                dao.getMyBookings(student.getStudentId());
        req.setAttribute("bookings", bookings);

        req.getRequestDispatcher("studentDashboard.jsp")
                .forward(req, resp);
    }
}
