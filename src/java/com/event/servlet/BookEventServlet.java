package com.event.servlet;

import com.event.dao.EventDAO;
import com.event.model.Event;
import com.event.model.Registration;
import com.event.model.Student;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/bookEvent")
public class BookEventServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Encoding (important)
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        // Session check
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

        // Read eventId safely
        String eventIdParam = req.getParameter("eventId");
        int eventId;

        try {
            eventId = Integer.parseInt(eventIdParam);
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Invalid event selection.");
            req.getRequestDispatcher("studentDashboard.jsp").forward(req, resp);
            return;
        }

        EventDAO dao = new EventDAO();
        String status = dao.bookEvent(student.getStudentId(), eventId);

        // Handle booking result
        switch (status) {
            case "SUCCESS":
                req.setAttribute("msg", "Event booked successfully!");
                break;

            case "ALREADY_REGISTERED":
                req.setAttribute("error", "You are already registered for this event.");
                break;

            case "NO_SEATS":
                req.setAttribute("error", "No seats available for this event.");
                break;

            default:
                req.setAttribute("error", "Booking failed. Please try again.");
        }

        // Reload data for dashboard
        List<Event> events = dao.getAllEvents();
        req.setAttribute("events", events);

        List<Registration> bookings = dao.getMyBookings(student.getStudentId());
        req.setAttribute("bookings", bookings);

        // Forward back to dashboard
        req.getRequestDispatcher("studentDashboard.jsp").forward(req, resp);
    }
}
