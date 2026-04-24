import java.io.*;
import java.net.*;
import java.sql.*;

class ClientHandler implements Runnable {
    private final Socket clientSocket;

    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            Connection conn = DBConnection.getConnection()
        ) {
            String request;

         while ((request = in.readLine()) != null) {

   if (request.startsWith("GET_USER")) {
    int id = Integer.parseInt(request.split(":")[1]);

    PreparedStatement ps = conn.prepareStatement(
        "SELECT * FROM users WHERE id=?"
    );
    ps.setInt(1, id);

    ResultSet rs = ps.executeQuery();

    out.println("========================================");
    out.println("         USER INFORMATION");
    out.println("========================================");

    if (rs.next()) {
        out.println("ID       : " + rs.getInt("id"));
        out.println("Name     : " + rs.getString("name"));
        out.println("Email    : " + rs.getString("email"));
    } else {
        out.println("User not found.");
    }

    out.println("========================================");
    out.println("END");
}

    else if (request.equals("GET_ALL")) {

    Statement st = conn.createStatement();
    ResultSet rs = st.executeQuery("SELECT * FROM users");

    out.println("========================================");
    out.println("            ALL USERS LIST");
    out.println("========================================");

    while (rs.next()) {
        out.println("ID    : " + rs.getInt("id"));
        out.println("Name  : " + rs.getString("name"));
        out.println("Email : " + rs.getString("email"));
        out.println("----------------------------------------");
    }

    out.println("========================================");
    out.println("END");
}

   else if (request.equals("GET_COURSES")) {

    Statement st = conn.createStatement();
    ResultSet rs = st.executeQuery("SELECT * FROM courses");

    out.println("========================================");
    out.println("           COURSE CATALOG");
    out.println("========================================");

    while (rs.next()) {
        out.println("Course ID   : " + rs.getInt("id"));
        out.println("Course Name : " + rs.getString("course_name"));
        out.println("----------------------------------------");
    }

    out.println("========================================");
    out.println("END");
}

   else if (request.startsWith("GET_ENROLL")) {

    int userId = Integer.parseInt(request.split(":")[1]);

    PreparedStatement ps = conn.prepareStatement(
        "SELECT u.name, c.course_name " +
        "FROM enrollments e " +
        "JOIN users u ON e.user_id = u.id " +
        "JOIN courses c ON e.course_id = c.id " +
        "WHERE u.id = ?"
    );
    ps.setInt(1, userId);

    ResultSet rs = ps.executeQuery();

    out.println("========================================");
    out.println("         ENROLLMENT DETAILS");
    out.println("========================================");

    boolean found = false;

    while (rs.next()) {
        found = true;
        out.println("Student : " + rs.getString("name"));
        out.println("Course  : " + rs.getString("course_name"));
        out.println("----------------------------------------");
    }

    if (!found) {
        out.println("No enrollments found.");
    }

    out.println("========================================");
    out.println("END");
}

    else {
        out.println("Invalid request");
        out.println("END");
    }
}

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}