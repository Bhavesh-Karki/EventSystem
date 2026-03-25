package com.event.servlet;

import com.event.dao.EventDAO;
import com.event.model.Student;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * RegisterServlet - Handles student registration
 * 
 * KEY FIXES:
 * 1. Uses trim() for proper string validation
 * 2. Added email format validation
 * 3. Added phone number validation
 * 4. Better error messages
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Set character encoding for Tomcat 11 compatibility
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        // Read form parameters
        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String phone = req.getParameter("phone");

        // ✅ FIX: Basic validation with trim() to handle whitespace-only inputs
        if (name == null || name.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.trim().isEmpty()
                || phone == null || phone.trim().isEmpty()) {

            System.err.println("❌ Registration validation failed: Empty fields");
            req.setAttribute("error", "All fields are required.");
            req.getRequestDispatcher("register.jsp").forward(req, resp);
            return;
        }

        // ✅ FIX: Email format validation
        if (!email.trim().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            System.err.println("❌ Invalid email format: " + email);
            req.setAttribute("error", "Please enter a valid email address.");
            req.getRequestDispatcher("register.jsp").forward(req, resp);
            return;
        }

        // ✅ FIX: Phone number validation (10-15 digits)
        if (!phone.trim().matches("^[0-9]{10,15}$")) {
            System.err.println("❌ Invalid phone format: " + phone);
            req.setAttribute("error", "Phone number must be 10-15 digits.");
            req.getRequestDispatcher("register.jsp").forward(req, resp);
            return;
        }

        // ✅ FIX: Create student object with trimmed values
        Student student = new Student(
            name.trim(), 
            email.trim(), 
            password,  // Don't trim password in case user intentionally used spaces
            phone.trim()
        );

        // Attempt to register student
        EventDAO dao = new EventDAO();
        boolean registered = dao.registerStudent(student);

        if (registered) {
            // Registration successful
            req.setAttribute("msg", "✅ Registration successful! Please login.");
            System.out.println("✅ New student registered: " + email.trim());
            req.getRequestDispatcher("login.jsp").forward(req, resp);
            
        } else {
            // Registration failed - likely duplicate email or database error
            req.setAttribute("error", "❌ Email already exists or database error occurred.");
            System.err.println("❌ Failed to register student: " + email.trim());
            req.getRequestDispatcher("register.jsp").forward(req, resp);
        }
    }
}
