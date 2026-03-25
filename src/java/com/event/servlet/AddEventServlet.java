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

/**
 * AddEventServlet - Handles adding new events from admin panel
 * 
 * KEY FIXES:
 * 1. Uses trim() for proper string validation
 * 2. Always loads events before forwarding to dashboard
 * 3. Better error handling and validation
 */
@WebServlet("/addEvent")
public class AddEventServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Set character encoding for Tomcat 11 compatibility
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        // ✅ Session security check - ensure admin is logged in
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("admin") == null) {
            System.err.println("❌ Unauthorized access attempt to addEvent");
            resp.sendRedirect("adminLogin.jsp");
            return;
        }

        // Read form parameters
        String eventName = req.getParameter("eventName");
        String eventDate = req.getParameter("eventDate");
        String venue = req.getParameter("venue");
        String seatsParam = req.getParameter("totalSeats");

        // ✅ FIX: Proper validation with trim() to handle whitespace-only inputs
        if (eventName == null || eventName.trim().isEmpty()
                || eventDate == null || eventDate.trim().isEmpty()
                || venue == null || venue.trim().isEmpty()
                || seatsParam == null || seatsParam.trim().isEmpty()) {

            System.err.println("❌ Validation failed: Empty or null fields");
            req.setAttribute("error", "All fields are required.");
            
            // ✅ CRITICAL FIX: Load events before forwarding to dashboard
            EventDAO dao = new EventDAO();
            List<Event> events = dao.getAllEvents();
            req.setAttribute("events", events);
            
            req.getRequestDispatcher("adminDashboard.jsp").forward(req, resp);
            return;
        }

        // Validate and parse total seats
        int totalSeats;
        try {
            totalSeats = Integer.parseInt(seatsParam.trim());
            
            // ✅ FIX: Ensure seats is a positive number
            if (totalSeats <= 0) {
                throw new NumberFormatException("Seats must be positive");
            }
            
        } catch (NumberFormatException e) {
            System.err.println("❌ Invalid total seats value: " + seatsParam);
            req.setAttribute("error", "Total seats must be a valid positive number.");
            
            // ✅ CRITICAL FIX: Load events before forwarding
            EventDAO dao = new EventDAO();
            List<Event> events = dao.getAllEvents();
            req.setAttribute("events", events);
            
            req.getRequestDispatcher("adminDashboard.jsp").forward(req, resp);
            return;
        }

        // Create Event object with trimmed values
        Event event = new Event();
        event.setEventName(eventName.trim());
        event.setEventDate(eventDate);
        event.setVenue(venue.trim());
        event.setTotalSeats(totalSeats);

        // Attempt to add event to database
        EventDAO dao = new EventDAO();
        boolean success = dao.addEvent(event);

        // Set appropriate message based on result
        if (success) {
            req.setAttribute("msg", "✅ Event added successfully!");
            System.out.println("✅ Event added: " + eventName.trim());
        } else {
            req.setAttribute("error", "❌ Failed to add event. Please check database connection.");
            System.err.println("❌ Failed to add event: " + eventName.trim());
        }

        // ✅ CRITICAL FIX: Always load updated event list before forwarding to dashboard
        // This ensures the dashboard displays current data whether add succeeds or fails
        List<Event> events = dao.getAllEvents();
        req.setAttribute("events", events);

        // Forward to admin dashboard
        req.getRequestDispatcher("adminDashboard.jsp").forward(req, resp);
    }
}
