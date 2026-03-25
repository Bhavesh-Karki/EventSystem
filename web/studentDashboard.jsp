<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.event.model.Student" %>
<%@ page import="com.event.model.Event" %>
<%@ page import="com.event.model.Registration" %>

<!DOCTYPE html>
<html>
<head>
    <title>Student Dashboard</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

<%
    Student student = (Student) session.getAttribute("student");
    if (student == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>

<!-- ✅ NAVBAR -->
<div class="navbar">
    <a class="brand" href="index.jsp">🎓 EventSystem</a>
    <div>
        <a href="studentDashboard">Dashboard</a>
        <a href="#">Welcome, <%= student.getName() %></a>
        <a href="logout">Logout</a>
    </div>
</div>

<div class="container">

    <h2 style="text-align:center;">Welcome, <%= student.getName() %></h2>

    <!-- SUCCESS MESSAGE -->
    <% if(request.getAttribute("msg") != null) { %>
        <div class="msg-success">
            <%= request.getAttribute("msg") %>
        </div>
    <% } %>

    <!-- ERROR MESSAGE -->
    <% if(request.getAttribute("error") != null) { %>
        <div class="msg-error">
            <%= request.getAttribute("error") %>
        </div>
    <% } %>

    <!-- ================= AVAILABLE EVENTS ================= -->
    <h3>📋 Available Events</h3>

    <table class="styled-table">
        <tr>
            <th>Event</th>
            <th>Date</th>
            <th>Venue</th>
            <th>Seats</th>
            <th>Action</th>
        </tr>

        <%
            List<Event> events = (List<Event>) request.getAttribute("events");
            if (events != null) {
                for (Event e : events) {
        %>
        <tr>
            <td><%= e.getEventName() %></td>
            <td><%= e.getEventDate() %></td>
            <td><%= e.getVenue() %></td>
            <td>
                <% if(e.getAvailableSeats() > 0){ %>
                    <span class="seats-available">
                        <%= e.getAvailableSeats() %>/<%= e.getTotalSeats() %>
                    </span>
                <% } else { %>
                    <span class="seats-full">FULL</span>
                <% } %>
            </td>
            <td>
                <% if(e.getAvailableSeats() > 0){ %>
                <form action="bookEvent" method="post">
                    <input type="hidden" name="eventId" value="<%= e.getEventId() %>">
                    <button type="submit" class="btn">Book</button>
                </form>
                <% } %>
            </td>
        </tr>
        <% } } %>
    </table>

    <br><br>

    <!-- ================= MY BOOKINGS ================= -->
    <h3>🎫 My Bookings</h3>

    <table class="styled-table">
        <tr>
            <th>Event</th>
            <th>Booked On</th>
            <th>Action</th>
        </tr>

        <%
            List<Registration> bookings =
                    (List<Registration>) request.getAttribute("bookings");

            if (bookings != null && !bookings.isEmpty()) {
                for (Registration r : bookings) {
        %>
        <tr>
            <td><%= r.getEventName() %></td>
            <td><%= r.getRegDate() %></td>
            <td>
                <form action="cancelBooking" method="post">
                    <input type="hidden" name="regId" value="<%= r.getRegId() %>">
                    <button type="submit" class="btn btn-danger">Cancel</button>
                </form>
            </td>
        </tr>
        <% } } else { %>
        <tr>
            <td colspan="3" style="text-align:center;">No bookings yet</td>
        </tr>
        <% } %>
    </table>

</div>

</body>
</html>
