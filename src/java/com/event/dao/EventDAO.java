package com.event.dao;

import com.event.model.Student;
import com.event.model.Event;
import com.event.model.Registration;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.CallableStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * EventDAO - Database Access Object for Event Management System
 * 
 * IMPORTANT: Update DB_PASSWORD with your MySQL root password before deployment
 */
public class EventDAO {

    // ⚠️ DATABASE CONFIGURATION - UPDATE THESE VALUES
    private static final String DB_URL = "jdbc:mysql://localhost:3306/eventdb";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = ""; // ⬅️ CHANGE THIS TO YOUR MYSQL PASSWORD

    /**
     * Establishes database connection
     */
    private Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    /**
     * Register a new student
     * @param s Student object containing registration details
     * @return true if registration successful, false otherwise
     */
    public boolean registerStudent(Student s) {
        Connection con = null;
        PreparedStatement ps = null;
        try {
            con = getConnection();
            String sql = "INSERT INTO student(name, email, password, phone) VALUES(?,?,?,?)";
            ps = con.prepareStatement(sql);
            ps.setString(1, s.getName());
            ps.setString(2, s.getEmail());
            ps.setString(3, s.getPassword());
            ps.setString(4, s.getPhone());
            int result = ps.executeUpdate();
            System.out.println("✅ Student registered: " + s.getEmail());
            return result > 0;
        } catch (Exception e) {
            System.err.println("❌ Error in registerStudent: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(con, ps, null);
        }
    }

    /**
     * Authenticate student login
     * @param email Student email
     * @param password Student password
     * @return Student object if login successful, null otherwise
     */
    public Student loginStudent(String email, String password) {
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = getConnection();
            String sql = "SELECT * FROM student WHERE email=? AND password=?";
            ps = con.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);
            rs = ps.executeQuery();
            if (rs.next()) {
                Student s = new Student();
                s.setStudentId(rs.getInt("student_id"));
                s.setName(rs.getString("name"));
                s.setEmail(rs.getString("email"));
                s.setPhone(rs.getString("phone"));
                System.out.println("✅ Student logged in: " + email);
                return s;
            }
        } catch (Exception e) {
            System.err.println("❌ Error in loginStudent: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(con, ps, rs);
        }
        return null;
    }

    /**
     * Get all events with available seats (using MySQL function)
     * @return List of all events
     */
    public List<Event> getAllEvents() {
        List<Event> list = new ArrayList<>();
        Connection con = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            con = getConnection();
            String sql = "SELECT *, get_available_seats(event_id) AS seats FROM event";
            st = con.createStatement();
            rs = st.executeQuery(sql);
            while (rs.next()) {
                Event e = new Event();
                e.setEventId(rs.getInt("event_id"));
                e.setEventName(rs.getString("event_name"));
                e.setEventDate(rs.getString("event_date"));
                e.setVenue(rs.getString("venue"));
                e.setTotalSeats(rs.getInt("total_seats"));
                e.setAvailableSeats(rs.getInt("seats"));
                list.add(e);
            }
            System.out.println("✅ Loaded " + list.size() + " events");
        } catch (Exception e) {
            System.err.println("❌ Error in getAllEvents: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(con, st, rs);
        }
        return list;
    }

    /**
     * Book an event for a student (using stored procedure)
     * @param studentId Student ID
     * @param eventId Event ID
     * @return Status: SUCCESS, NO_SEATS, ALREADY_REGISTERED, or ERROR
     */
    public String bookEvent(int studentId, int eventId) {
        Connection con = null;
        CallableStatement cs = null;
        try {
            con = getConnection();
            cs = con.prepareCall("{CALL register_event(?, ?, ?)}");
            cs.setInt(1, studentId);
            cs.setInt(2, eventId);
            cs.registerOutParameter(3, Types.VARCHAR);
            cs.execute();
            String status = cs.getString(3);
            System.out.println("✅ Booking status: " + status + " for student " + studentId);
            return status;
        } catch (Exception e) {
            System.err.println("❌ Error in bookEvent: " + e.getMessage());
            e.printStackTrace();
            return "ERROR";
        } finally {
            closeResources(con, cs, null);
        }
    }

    /**
     * Cancel a registration (using stored procedure)
     * @param regId Registration ID
     * @return Status: SUCCESS, NOT_FOUND, or ERROR
     */
    public String cancelRegistration(int regId) {
        Connection con = null;
        CallableStatement cs = null;
        try {
            con = getConnection();
            cs = con.prepareCall("{CALL cancel_registration(?, ?)}");
            cs.setInt(1, regId);
            cs.registerOutParameter(2, Types.VARCHAR);
            cs.execute();
            String status = cs.getString(2);
            System.out.println("✅ Cancellation status: " + status + " for reg_id " + regId);
            return status;
        } catch (Exception e) {
            System.err.println("❌ Error in cancelRegistration: " + e.getMessage());
            e.printStackTrace();
            return "ERROR";
        } finally {
            closeResources(con, cs, null);
        }
    }

    /**
     * Get student's bookings
     * @param studentId Student ID
     * @return List of registrations
     */
    public List<Registration> getMyBookings(int studentId) {
        List<Registration> list = new ArrayList<>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = getConnection();
            String sql = "SELECT r.reg_id, r.reg_date, e.event_name " +
                         "FROM registration r JOIN event e ON r.event_id = e.event_id " +
                         "WHERE r.student_id = ?";
            ps = con.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Registration reg = new Registration();
                reg.setRegId(rs.getInt("reg_id"));
                reg.setRegDate(rs.getString("reg_date"));
                reg.setEventName(rs.getString("event_name"));
                list.add(reg);
            }
            System.out.println("✅ Loaded " + list.size() + " bookings for student " + studentId);
        } catch (Exception e) {
            System.err.println("❌ Error in getMyBookings: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(con, ps, rs);
        }
        return list;
    }

    /**
     * Add a new event (trigger auto-sets available_seats)
     * @param ev Event object
     * @return true if successful, false otherwise
     */
    public boolean addEvent(Event ev) {
        Connection con = null;
        PreparedStatement ps = null;
        try {
            con = getConnection();
            // ✅ FIX: Let the trigger handle available_seats
            // Don't insert available_seats column - trigger will set it equal to total_seats
            String sql = "INSERT INTO event(event_name, event_date, venue, total_seats) VALUES(?,?,?,?)";
            ps = con.prepareStatement(sql);
            ps.setString(1, ev.getEventName());
            ps.setString(2, ev.getEventDate());
            ps.setString(3, ev.getVenue());
            ps.setInt(4, ev.getTotalSeats());
            int result = ps.executeUpdate();
            System.out.println("✅ Event added successfully: " + ev.getEventName());
            return result > 0;
        } catch (Exception e) {
            System.err.println("❌ Error in addEvent: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(con, ps, null);
        }
    }

    /**
     * Delete an event and its registrations
     * @param eventId Event ID
     * @return true if successful, false otherwise
     */
    public boolean deleteEvent(int eventId) {
        Connection con = null;
        PreparedStatement ps1 = null;
        PreparedStatement ps2 = null;
        try {
            con = getConnection();
            // First delete registrations (foreign key constraint)
            ps1 = con.prepareStatement("DELETE FROM registration WHERE event_id=?");
            ps1.setInt(1, eventId);
            ps1.executeUpdate();

            // Then delete event
            ps2 = con.prepareStatement("DELETE FROM event WHERE event_id=?");
            ps2.setInt(1, eventId);
            int result = ps2.executeUpdate();
            System.out.println("✅ Event deleted successfully: ID " + eventId);
            return result > 0;
        } catch (Exception e) {
            System.err.println("❌ Error in deleteEvent: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (ps1 != null) ps1.close();
                if (ps2 != null) ps2.close();
                if (con != null) con.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Get participants for an event (using stored procedure)
     * @param eventId Event ID
     * @return List of registrations with student details
     */
    public List<Registration> getParticipants(int eventId) {
        List<Registration> list = new ArrayList<>();
        Connection con = null;
        CallableStatement cs = null;
        ResultSet rs = null;
        try {
            con = getConnection();
            cs = con.prepareCall("{CALL get_participants(?)}");
            cs.setInt(1, eventId);
            rs = cs.executeQuery();
            while (rs.next()) {
                Registration r = new Registration();
                r.setStudentName(rs.getString("name"));
                r.setStudentEmail(rs.getString("email"));
                r.setRegDate(rs.getString("reg_date"));
                list.add(r);
            }
            System.out.println("✅ Loaded " + list.size() + " participants for event " + eventId);
        } catch (Exception e) {
            System.err.println("❌ Error in getParticipants: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(con, cs, rs);
        }
        return list;
    }

    /**
     * Close database resources properly
     */
    private void closeResources(Connection con, Statement st, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (st != null) st.close();
            if (con != null) con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
