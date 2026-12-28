package org.blooddonation.servlet;

import org.blooddonation.config.DBConnection;
import org.blooddonation.config.PasswordUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.json.JSONObject;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "http://localhost:63342");
        response.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
        response.setHeader("Access-Control-Allow-Credentials", "true");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "http://localhost:63342");
        response.setHeader("Access-Control-Allow-Credentials", "true");

        JSONObject result = new JSONObject();

        try {
            JSONObject data = new JSONObject(request.getReader().lines()
                    .reduce("", (a, b) -> a + b));

            String email = data.getString("email");
            String password = data.getString("password");

            String sql = "SELECT user_id, full_name, email, password, role FROM users WHERE email = ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, email);

                try (ResultSet rs = stmt.executeQuery()) {

                    if (rs.next() && PasswordUtil.verifyPassword(
                            password, rs.getString("password"))) {

                        HttpSession session = request.getSession(true);

                        session.setAttribute("userId", rs.getInt("user_id"));
                        session.setAttribute("fullName", rs.getString("full_name"));
                        session.setAttribute("email", rs.getString("email"));
                        session.setAttribute("role", rs.getString("role"));

                        result.put("success", true);
                        result.put("message", "Login successful!");
                        result.put("fullName", rs.getString("full_name"));
                        result.put("role", rs.getString("role"));

                    } else {
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        result.put("success", false);
                        result.put("message", "Invalid email or password.");
                    }
                }
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            result.put("success", false);
            result.put("message", "Login failed. Please try again.");
            e.printStackTrace();
        }

        response.getWriter().write(result.toString());
    }
}