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

@WebServlet("/cancelBooking")
public class CancelBookingServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Encoding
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

        // Read registration ID safely
        String regIdParam = req.getParameter("regId");
        int regId;

        try {
            regId = Integer.parseInt(regIdParam);
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Invalid booking selection.");
            req.getRequestDispatcher("studentDashboard.jsp").forward(req, resp);
            return;
        }

        EventDAO dao = new EventDAO();
        String status = dao.cancelRegistration(regId);

        if ("SUCCESS".equals(status)) {
            req.setAttribute("msg", "Booking cancelled successfully!");
        } else {
            req.setAttribute("error", "Cancellation failed. Please try again.");
        }

        // Reload dashboard data
        List<Event> events = dao.getAllEvents();
        req.setAttribute("events", events);

        List<Registration> bookings = dao.getMyBookings(student.getStudentId());
        req.setAttribute("bookings", bookings);

        // Forward back to dashboard
        req.getRequestDispatcher("studentDashboard.jsp").forward(req, resp);
    }
}
