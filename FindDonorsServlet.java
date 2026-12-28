package org.blooddonation.servlet;

import org.blooddonation.config.DBConnection;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/find-donors")
public class FindDonorsServlet extends HttpServlet {

    private void setCors(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "http://localhost:63342");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Allow-Methods", "GET, OPTIONS");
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
        JSONArray donors = new JSONArray();

        try {
            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("userId") == null) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                result.put("success", false);
                result.put("message", "Please log in first.");
            } else {
                String role = (String) session.getAttribute("role");

                if (!"RECIPIENT".equals(role)
                        && !"HOSPITAL".equals(role)
                        && !"ADMIN".equals(role)) {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    result.put("success", false);
                    result.put("message", "You are not authorized to search donors.");
                } else {
                    String bloodGroup = request.getParameter("bloodGroup");

                    String sql = """
                            SELECT u.full_name, u.phone,
                                   d.blood_group, d.address
                            FROM donors d
                            JOIN users u ON d.user_id = u.user_id
                            WHERE d.blood_group = ?
                            AND d.available = TRUE
                            """;

                    try (Connection conn = DBConnection.getConnection();
                         PreparedStatement stmt = conn.prepareStatement(sql)) {

                        stmt.setString(1, bloodGroup);

                        try (ResultSet rs = stmt.executeQuery()) {
                            while (rs.next()) {
                                JSONObject donor = new JSONObject();

                                donor.put("fullName", rs.getString("full_name"));
                                donor.put("phone", rs.getString("phone"));
                                donor.put("bloodGroup", rs.getString("blood_group"));
                                donor.put("address", rs.getString("address"));

                                donors.put(donor);
                            }
                        }
                    }

                    result.put("success", true);
                    result.put("donors", donors);
                }
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            result.put("success", false);
            result.put("message", "Unable to search donors.");
            e.printStackTrace();
        }

        response.getWriter().write(result.toString());
    }
}