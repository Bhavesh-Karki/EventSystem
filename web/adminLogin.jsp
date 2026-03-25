<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>Admin Login</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <div class="navbar">
        <a class="brand" href="index.jsp">🎓 EventSystem</a>
        <div>
            <a href="login.jsp">Student Login</a>
        </div>
    </div>

    <div class="container">
        <h2>Admin Login</h2>

        <% if(request.getAttribute("error") != null) { %>
            <div class="msg-error"><%= request.getAttribute("error") %></div>
        <% } %>

        <div class="form-box">
            <form action="adminLogin" method="post">
                <div class="form-group">
                    <label>Admin Email</label>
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