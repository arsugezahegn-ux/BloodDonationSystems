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

@WebServlet("/cancel-request")
public class CancelRequestServlet extends HttpServlet {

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
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        setCors(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        JSONObject result = new JSONObject();

        try {
            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("userId") == null
                    || !"RECIPIENT".equals(session.getAttribute("role"))) {

                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                result.put("success", false);
                result.put("message", "Please log in as a recipient.");

            } else {

                int userId = (int) session.getAttribute("userId");

                JSONObject data = new JSONObject(
                        request.getReader().lines().reduce("", (a, b) -> a + b)
                );

                int requestId = data.getInt("requestId");

                String sql = """
                    UPDATE blood_requests
                    SET status = 'Rejected'
                    WHERE request_id = ?
                    AND user_id = ?
                    AND status = 'Pending'
                    """;

                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(sql)) {

                    stmt.setInt(1, requestId);
                    stmt.setInt(2, userId);

                    int updated = stmt.executeUpdate();

                    if (updated > 0) {
                        result.put("success", true);
                        result.put("message", "Blood request cancelled successfully!");
                    } else {
                        result.put("success", false);
                        result.put("message",
                                "Request not found or it can no longer be cancelled.");
                    }
                }
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            result.put("success", false);
            result.put("message", "Unable to cancel blood request.");
            e.printStackTrace();
        }

        response.getWriter().write(result.toString());
    }
}