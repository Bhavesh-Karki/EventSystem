package com.event.servlet;

import com.event.dao.EventDAO;
import com.event.model.Event;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/deleteEvent")
public class DeleteEventServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Encoding
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        // Session check (admin only)
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("admin") == null) {
            resp.sendRedirect("adminLogin.jsp");
            return;
        }

        // Read eventId safely
        String eventIdParam = req.getParameter("eventId");
        int eventId;

        try {
            eventId = Integer.parseInt(eventIdParam);
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Invalid event selection.");
            req.getRequestDispatcher("adminDashboard.jsp").forward(req, resp);
            return;
        }

        EventDAO dao = new EventDAO();
        boolean deleted = dao.deleteEvent(eventId);

        if (deleted) {
            req.setAttribute("msg", "Event deleted successfully!");
        } else {
            req.setAttribute("error", "Failed to delete event.");
        }

        // Reload event list
        List<Event> events = dao.getAllEvents();
        req.setAttribute("events", events);

        // Forward to dashboard
        req.getRequestDispatcher("adminDashboard.jsp").forward(req, resp);
    }
}
