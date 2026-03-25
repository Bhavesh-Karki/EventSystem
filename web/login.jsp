<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>Student Login</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <div class="navbar">
        <a class="brand" href="index.jsp">🎓 EventSystem</a>
        <div>
            <a href="register.jsp">Register</a>
            <a href="adminLogin.jsp">Admin</a>
        </div>
    </div>

    <div class="container">
        <h2>Student Login</h2>

        <% if(request.getAttribute("msg") != null) { %>
            <div class="msg-success"><%= request.getAttribute("msg") %></div>
        <% } %>
        <% if(request.getAttribute("error") != null) { %>
            <div class="msg-error"><%= request.getAttribute("error") %></div>
        <% } %>

        <div class="form-box">
            <form action="login" method="post">
                <div class="form-group">
                    <label>Email</label>
                    <input type="email" name="email" required>
                </div>
                <div class="form-group">
                    <label>Password</label>
                    <input type="password" name="password" required>
                </div>
                <button type="submit" class="btn">Login</button>
            </form>
        </div>
    </div>
</body>
</html>
