package org.blooddonation.servlet;

import org.blooddonation.config.DBConnection;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.json.JSONObject;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

@WebServlet("/donor-profile")
public class DonorProfileServlet extends HttpServlet {

    private void setCors(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "http://localhost:63342");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
    }

    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response) {
        setCors(response);
    }
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        setCors(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        JSONObject result = new JSONObject();

        try {
            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("userId") == null
                    || !"DONOR".equals(session.getAttribute("role"))) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                result.put("success", false);
                result.put("message", "Please log in as a donor.");
            } else {
                int userId = (int) session.getAttribute("userId");

                String sql = "SELECT blood_group, age, gender, address, available FROM donors WHERE user_id = ?";

                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(sql)) {

                    stmt.setInt(1, userId);

                    try (java.sql.ResultSet rs = stmt.executeQuery()) {
                        result.put("success", true);

                        if (rs.next()) {
                            result.put("profileExists", true);
                            result.put("bloodGroup", rs.getString("blood_group"));
                            result.put("age", rs.getInt("age"));
                            result.put("gender", rs.getString("gender"));
                            result.put("address", rs.getString("address"));
                            result.put("available", rs.getBoolean("available"));
                        } else {
                            result.put("profileExists", false);
                        }
                    }
                }
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            result.put("success", false);
            result.put("message", "Unable to load donor profile.");
            e.printStackTrace();
        }

        response.getWriter().write(result.toString());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        setCors(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        JSONObject result = new JSONObject();

        try {
            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("userId") == null
                    || !"DONOR".equals(session.getAttribute("role"))) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                result.put("success", false);
                result.put("message", "Please log in as a donor.");
                response.getWriter().write(result.toString());
                return;
            }

            int userId = (int) session.getAttribute("userId");

            JSONObject data = new JSONObject(request.getReader().lines()
                    .reduce("", (a, b) -> a + b));

            String bloodGroup = data.getString("bloodGroup");
            int age = data.getInt("age");
            String gender = data.getString("gender");
            String address = data.getString("address");
            boolean available = data.getBoolean("available");

            String sql = """
                    INSERT INTO donors
                    (user_id, blood_group, age, gender, address, available)
                    VALUES (?, ?, ?, ?, ?, ?)
                    ON DUPLICATE KEY UPDATE
                    blood_group = VALUES(blood_group),
                    age = VALUES(age),
                    gender = VALUES(gender),
                    address = VALUES(address),
                    available = VALUES(available)
                    """;

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, userId);
                stmt.setString(2, bloodGroup);
                stmt.setInt(3, age);
                stmt.setString(4, gender);
                stmt.setString(5, address);
                stmt.setBoolean(6, available);

                stmt.executeUpdate();

                result.put("success", true);
                result.put("message", "Donor profile saved successfully!");
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            result.put("success", false);
            result.put("message", "Unable to save donor profile.");
            e.printStackTrace();
        }

        response.getWriter().write(result.toString());
    }
}