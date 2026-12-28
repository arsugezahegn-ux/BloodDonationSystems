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

@WebServlet("/hospital-requests")
public class HospitalRequestsServlet extends HttpServlet {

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
        JSONArray requests = new JSONArray();

        try {
            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("userId") == null
                    || !"HOSPITAL".equals(session.getAttribute("role"))) {

                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                result.put("success", false);
                result.put("message", "Please log in as hospital staff.");

            } else {

                String sql = """
                    SELECT br.request_id, u.full_name, u.phone,
                           br.blood_group, br.units_needed,
                           br.urgency, br.status, br.request_date
                    FROM blood_requests br
                    JOIN users u ON br.user_id = u.user_id
                    ORDER BY
                    CASE WHEN br.urgency = 'Emergency' THEN 0 ELSE 1 END,
                    br.request_date DESC
                    """;

                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(sql);
                     ResultSet rs = stmt.executeQuery()) {

                    while (rs.next()) {
                        JSONObject item = new JSONObject();

                        item.put("requestId", rs.getInt("request_id"));
                        item.put("recipientName", rs.getString("full_name"));
                        item.put("phone", rs.getString("phone"));
                        item.put("bloodGroup", rs.getString("blood_group"));
                        item.put("unitsNeeded", rs.getInt("units_needed"));
                        item.put("urgency", rs.getString("urgency"));
                        item.put("status", rs.getString("status"));
                        item.put("requestDate", rs.getTimestamp("request_date").toString());

                        requests.put(item);
                    }
                }

                result.put("success", true);
                result.put("requests", requests);
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            result.put("success", false);
            result.put("message", "Unable to load blood requests.");
            e.printStackTrace();
        }

        response.getWriter().write(result.toString());
    }
}