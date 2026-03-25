package com.event.servlet;

import com.event.model.Student;
import com.event.model.Event;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String URL =
            "jdbc:mysql://localhost:3306/eventdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String email = req.getParameter("email");
        String password = req.getParameter("password");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);

            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM student WHERE email=? AND password=?");
            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                Student s = new Student();
                s.setStudentId(rs.getInt("student_id"));
                s.setName(rs.getString("name"));
                s.setEmail(rs.getString("email"));

                HttpSession session = req.getSession();
                session.setAttribute("student", s);

                Statement st = conn.createStatement();
                ResultSet ev = st.executeQuery("SELECT * FROM event");

                List<Event> events = new ArrayList<>();

                while (ev.next()) {
                    Event e = new Event();
                    e.setEventId(ev.getInt("event_id"));
                    e.setEventName(ev.getString("event_name"));
                    e.setEventDate(ev.getString("event_date"));
                    e.setVenue(ev.getString("venue"));
                    e.setTotalSeats(ev.getInt("total_seats"));
                    e.setAvailableSeats(ev.getInt("available_seats"));
                    events.add(e);
                }

                req.setAttribute("events", events);

                req.getRequestDispatcher("studentDashboard.jsp")
                        .forward(req, resp);

            } else {
                req.setAttribute("error", "Invalid email or password");
                req.getRequestDispatcher("login.jsp")
                        .forward(req, resp);
            }

            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect("error.jsp");
        }
    }
}
