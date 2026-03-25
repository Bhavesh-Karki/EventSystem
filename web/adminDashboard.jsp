<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.*, com.event.model.*" %>
<!DOCTYPE html>
<html>
<head>
    <title>Admin Dashboard</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <%
        if (session.getAttribute("admin") == null) {
            response.sendRedirect("adminLogin.jsp");
            return;
        }
    %>

    <div class="navbar">
        <a class="brand" href="index.jsp">🎓 EventSystem</a>
        <div>
            <a href="#">Admin Panel</a>
            <a href="logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <% if(request.getAttribute("msg") != null) { %>
            <div class="msg-success"><%= request.getAttribute("msg") %></div>
        <% } %>
        <% if(request.getAttribute("error") != null) { %>
            <div class="msg-error"><%= request.getAttribute("error") %></div>
        <% } %>

        <!-- ADD EVENT FORM -->
        <h2>➕ Add New Event</h2>
        <div class="form-box">
            <form action="addEvent" method="post">
                <div class="form-group">
                    <label>Event Name</label>
                    <input type="text" name="eventName" required>
                </div>
                <div class="form-group">
                    <label>Event Date</label>
                    <input type="date" name="eventDate" required>
                </div>
                <div class="form-group">
                    <label>Venue</label>
                    <input type="text" name="venue" required>
                </div>
                <div class="form-group">
                    <label>Total Seats</label>
                    <input type="number" name="totalSeats" min="1" required>
                </div>
                <button type="submit" class="btn">Add Event</button>
            </form>
        </div>

        <br>

        <!-- EVENTS TABLE -->
        <h2>📋 All Events</h2>
        <table>
            <tr>
                <th>ID</th>
                <th>Event</th>
                <th>Date</th>
                <th>Venue</th>
                <th>Seats</th>
                <th>Actions</th>
            </tr>
            <%
                List<Event> events = (List<Event>) request.getAttribute("events");
                if (events != null) {
                    for (Event e : events) {
            %>
            <tr>
                <td><%= e.getEventId() %></td>
                <td><%= e.getEventName() %></td>
                <td><%= e.getEventDate() %></td>
                <td><%= e.getVenue() %></td>
                <td><%= e.getAvailableSeats() %>/<%= e.getTotalSeats() %></td>
                <td>
                    <a href="viewParticipants?eventId=<%= e.getEventId() %>&eventName=<%= e.getEventName() %>"
                       class="btn btn-small">Participants</a>
                    <form action="deleteEvent" method="post" style="display:inline">
                        <input type="hidden" name="eventId" value="<%= e.getEventId() %>">
                        <button type="submit" class="btn btn-small btn-danger"
                                onclick="return confirm('Delete this event?')">Delete</button>
                    </form>
                </td>
            </tr>
            <%  } } %>
        </table>
    </div>
</body>
</html>