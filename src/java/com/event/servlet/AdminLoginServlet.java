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
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

/**
 * AdminLoginServlet - Handles admin authentication and dashboard access
 * 
 * KEY FIX: This servlet now properly loads events after successful login
 * and when an already-logged-in admin accesses the page
 */
@WebServlet("/adminLogin")
public class AdminLoginServlet extends HttpServlet {

    // ⚠️ DATABASE CONFIGURATION - MUST MATCH EventDAO
    private static final String DB_URL = "jdbc:mysql://localhost:3306/eventdb";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = ""; // ⬅️ CHANGE THIS TO YOUR MYSQL PASSWORD

    /**
     * Handle GET requests - Check if admin is already logged in
     * ✅ FIX: Load events for already logged-in admins
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        // Check for existing admin session
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("admin") != null) {
            // Admin already logged in - load events and show dashboard
            EventDAO dao = new EventDAO();
            List<Event> events = dao.getAllEvents();
            req.setAttribute("events", events);
            req.getRequestDispatcher("adminDashboard.jsp").forward(req, resp);
            return;
        }
        
        // Not logged in - redirect to login page
        resp.sendRedirect("adminLogin.jsp");
    }

    /**
     * Handle POST requests - Process admin login form
     * ✅ FIX: Load events after successful authentication
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Set character encoding for Tomcat 11 compatibility
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        // Get form parameters
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        // Basic validation
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            req.setAttribute("error", "Email and password are required.");
            req.getRequestDispatcher("adminLogin.jsp").forward(req, resp);
            return;
        }

        // Database authentication
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            // Establish database connection
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            
            // Query admin table
            String sql = "SELECT * FROM admin WHERE email=? AND password=?";
            ps = con.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);
            rs = ps.executeQuery();

            if (rs.next()) {
                // ✅ AUTHENTICATION SUCCESSFUL
                
                // Create admin session
                HttpSession session = req.getSession(true);
                session.setAttribute("admin", email);
                
                // ✅ KEY FIX: Load all events before forwarding to dashboard
                EventDAO dao = new EventDAO();
                List<Event> events = dao.getAllEvents();
                req.setAttribute("events", events);
                
                System.out.println("✅ Admin logged in successfully: " + email);
                System.out.println("✅ Loaded " + events.size() + " events for dashboard");
                
                // Forward to admin dashboard with events loaded
                req.getRequestDispatcher("adminDashboard.jsp").forward(req, resp);
                
            } else {
                // Authentication failed
                System.err.println("❌ Invalid admin login attempt: " + email);
                req.setAttribute("error", "Invalid email or password.");
                req.getRequestDispatcher("adminLogin.jsp").forward(req, resp);
            }
            
        } catch (ClassNotFoundException e) {
            System.err.println("❌ MySQL JDBC Driver not found: " + e.getMessage());
            req.setAttribute("error", "Database driver error. Check MySQL connector jar.");
            req.getRequestDispatcher("adminLogin.jsp").forward(req, resp);
            
        } catch (Exception e) {
            System.err.println("❌ Error in admin login: " + e.getMessage());
            e.printStackTrace();
            req.setAttribute("error", "Database connection error. Please check MySQL credentials and ensure MySQL is running.");
            req.getRequestDispatcher("adminLogin.jsp").forward(req, resp);
            
        } finally {
            // Clean up database resources
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}
