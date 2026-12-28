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

@WebServlet("/blood-request")
public class BloodRequestServlet extends HttpServlet {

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

                JSONObject data = new JSONObject(request.getReader().lines()
                        .reduce("", (a, b) -> a + b));

                String bloodGroup = data.getString("bloodGroup");
                int unitsNeeded = data.getInt("unitsNeeded");
                String urgency = data.getString("urgency");

                if (!bloodGroup.matches("^(A\\+|A-|B\\+|B-|AB\\+|AB-|O\\+|O-)$")
                        || unitsNeeded < 1 || unitsNeeded > 10
                        || !urgency.matches("Normal|Emergency")) {

                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    result.put("success", false);
                    result.put("message", "Please enter valid request details.");

                } else {
                    String sql = """
                            INSERT INTO blood_requests
                            (user_id, hospital_id, blood_group, units_needed, urgency)
                            VALUES (?, NULL, ?, ?, ?)
                            """;

                    try (Connection conn = DBConnection.getConnection();
                         PreparedStatement stmt = conn.prepareStatement(sql)) {

                        stmt.setInt(1, userId);
                        stmt.setString(2, bloodGroup);
                        stmt.setInt(3, unitsNeeded);
                        stmt.setString(4, urgency);

                        stmt.executeUpdate();

                        result.put("success", true);
                        result.put("message", "Blood request submitted successfully!");
                    }
                }
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            result.put("success", false);
            result.put("message", "Unable to submit blood request.");
            e.printStackTrace();
        }

        response.getWriter().write(result.toString());
    }
}