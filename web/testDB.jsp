<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.sql.*" %>
<html>
<head><title>DB Test</title></head>
<body>
<h2>Database Connection Test</h2>
<%
    Connection con = null;
    try {
        Class.forName("oracle.jdbc.driver.OracleDriver");
        out.println("<p style='color:green'>✅ Driver loaded</p>");

        // TRY OPTION 1: SID format
        try {
            con = DriverManager.getConnection(
                "jdbc:oracle:thin:@localhost:1521:xe", "system", "YourPasswordHere");
            out.println("<p style='color:green'>✅ Connected using SID: xe</p>");
        } catch (Exception e1) {
            out.println("<p style='color:red'>❌ SID:xe failed → " + e1.getMessage() + "</p>");

            // TRY OPTION 2: Service name format (Oracle 21c PDB)
            try {
                con = DriverManager.getConnection(
                    "jdbc:oracle:thin:@localhost:1521/XEPDB1", "system", "YourPasswordHere");
                out.println("<p style='color:green'>✅ Connected using Service: XEPDB1</p>");
            } catch (Exception e2) {
                out.println("<p style='color:red'>❌ Service:XEPDB1 also failed → " + e2.getMessage() + "</p>");
            }
        }

        if (con != null) {
            // Check if STUDENT table exists
            out.println("<h3>STUDENT Table Data:</h3>");
            Statement st = con.createStatement();
            try {
                ResultSet rs = st.executeQuery("SELECT * FROM STUDENT");
                out.println("<table border='1' cellpadding='5'>");
                out.println("<tr><th>ID</th><th>Name</th><th>Email</th><th>Password</th><th>Role</th></tr>");
                int count = 0;
                while (rs.next()) {
                    count++;
                    out.println("<tr>");
                    out.println("<td>" + rs.getInt("student_id") + "</td>");
                    out.println("<td>" + rs.getString("name") + "</td>");
                    out.println("<td>" + rs.getString("email") + "</td>");
                    out.println("<td>" + rs.getString("password") + "</td>");
                    out.println("<td>" + rs.getString("role") + "</td>");
                    out.println("</tr>");
                }
                out.println("</table>");
                out.println("<p>Total rows: " + count + "</p>");

                if (count == 0) {
                    out.println("<p style='color:red'>❌ STUDENT table is EMPTY!</p>");
                    out.println("<p>Tables might be in different database. Run this:</p>");
                    out.println("<pre>SELECT * FROM all_users WHERE username='SYSTEM';</pre>");
                }
            } catch (Exception te) {
                out.println("<p style='color:red'>❌ STUDENT table NOT FOUND → " + te.getMessage() + "</p>");
            }

            // Test INSERT
            out.println("<h3>Testing INSERT:</h3>");
            try {
                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO STUDENT VALUES(student_seq.NEXTVAL,?,?,?,'student')");
                ps.setString(1, "TestUser");
                ps.setString(2, "test" + System.currentTimeMillis() + "@mail.com");
                ps.setString(3, "test123");
                int rows = ps.executeUpdate();
                con.commit();
                out.println("<p style='color:green'>✅ INSERT worked! Rows affected: " + rows + "</p>");
            } catch (Exception ie) {
                out.println("<p style='color:red'>❌ INSERT failed → " + ie.getMessage() + "</p>");
            }

            con.close();
        }
    } catch (Exception e) {
        out.println("<p style='color:red'>❌ FATAL ERROR → " + e.getMessage() + "</p>");
        e.printStackTrace();
    }
%>
</body>
</html>