package com.event.servlet;

import com.event.dao.EventDAO;
import com.event.model.Registration;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/viewParticipants")
public class ViewParticipantsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Encoding
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        // Admin session check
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

        String eventName = req.getParameter("eventName");

        // DAO call
        EventDAO dao = new EventDAO();
        List<Registration> participants = dao.getParticipants(eventId);

        // Set attributes
        req.setAttribute("participants", participants);
        req.setAttribute("eventName", eventName);

        // Forward to view
        req.getRequestDispatcher("viewParticipants.jsp").forward(req, resp);
    }
}
