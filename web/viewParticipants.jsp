<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.event.model.Registration" %>
<!DOCTYPE html>
<html>
<head>
    <title>Participants</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

<div class="navbar">
    <a class="brand" href="index.jsp">🎓 EventSystem</a>
    <div>
        <a href="adminDashboard.jsp">Dashboard</a>
        <a href="logout">Logout</a>
    </div>
</div>

<div class="container">

    <h2 class="page-title">
        👥 Participants — <%= request.getAttribute("eventName") %>
    </h2>

    <div class="table-wrapper">
        <table class="modern-table">
            <tr>
                <th>#</th>
                <th>Name</th>
                <th>Email</th>
                <th>Registered On</th>
            </tr>

            <%
                List<Registration> list =
                        (List<Registration>) request.getAttribute("participants");

                if (list != null && !list.isEmpty()) {
                    int i = 1;
                    for (Registration r : list) {
            %>

            <tr>
                <td><%= i++ %></td>
                <td><%= r.getStudentName() %></td>
                <td><%= r.getStudentEmail() %></td>
                <td><%= r.getRegDate() %></td>
            </tr>

            <%  }
                } else { %>

            <tr>
                <td colspan="4" class="no-data">
                    No participants yet
                </td>
            </tr>

            <% } %>
        </table>
    </div>

</div>

</body>
</html>
