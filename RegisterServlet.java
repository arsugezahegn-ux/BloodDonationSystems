
package org.blooddonation.servlet;

import org.blooddonation.config.DBConnection;
import org.blooddonation.config.PasswordUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONObject;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Date;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doOptions(HttpServletRequest request,
                             HttpServletResponse response) {

        response.setHeader("Access-Control-Allow-Origin", "http://localhost:63342");
        response.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
        response.setStatus(HttpServletResponse.SC_OK);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "http://localhost:63342");

        JSONObject result = new JSONObject();

        try {
            String body = request.getReader()
                    .lines()
                    .reduce("", (a, b) -> a + b);

            JSONObject data = new JSONObject(body);

            String fullName = data.getString("fullName").trim();
            String email = data.getString("email").trim();
            String password = data.getString("password");
            String phone = data.getString("phone").trim();
            String role = data.getString("role").toUpperCase();

            if (fullName.isEmpty() || email.isEmpty()
                    || password.isEmpty() || phone.isEmpty()) {
                throw new IllegalArgumentException(
                        "All required fields must be completed."
                );
            }

            if (!role.equals("DONOR") && !role.equals("RECIPIENT")) {
                throw new IllegalArgumentException(
                        "Only donor and recipient registration is allowed."
                );
            }

            if (password.length() < 8) {
                throw new IllegalArgumentException(
                        "Password must contain at least 8 characters."
                );
            }

            String hashedPassword = PasswordUtil.hashPassword(password);

            try (Connection conn = DBConnection.getConnection()) {

                conn.setAutoCommit(false);

                try {
                    String userSql =
                            "INSERT INTO users " +
                                    "(full_name, email, password, phone, role) " +
                                    "VALUES (?, ?, ?, ?, ?)";

                    int userId;

                    try (PreparedStatement stmt = conn.prepareStatement(
                            userSql, Statement.RETURN_GENERATED_KEYS)) {

                        stmt.setString(1, fullName);
                        stmt.setString(2, email);
                        stmt.setString(3, hashedPassword);
                        stmt.setString(4, phone);
                        stmt.setString(5, role);

                        stmt.executeUpdate();

                        try (ResultSet keys = stmt.getGeneratedKeys()) {

                            if (!keys.next()) {
                                throw new Exception(
                                        "Unable to create user account."
                                );
                            }

                            userId = keys.getInt(1);
                        }
                    }

                    if (role.equals("DONOR")) {

                        boolean hasDonorInformation =
                                data.has("bloodGroup")
                                        && data.has("age");

                        if (hasDonorInformation) {

                            String donorSql =
                                    "INSERT INTO donors " +
                                            "(user_id, blood_group, age, gender, address, " +
                                            "available, preferred_hospital_id, " +
                                            "preferred_donation_date, registration_status) " +
                                            "VALUES (?, ?, ?, ?, ?, TRUE, ?, ?, 'PENDING')";

                            try (PreparedStatement stmt =
                                         conn.prepareStatement(donorSql)) {

                                stmt.setInt(1, userId);
                                stmt.setString(2, data.getString("bloodGroup"));
                                stmt.setInt(3, data.getInt("age"));

                                stmt.setString(4,
                                        data.optString("gender", null));

                                stmt.setString(5,
                                        data.optString("address", null));

                                if (data.has("preferredHospitalId")
                                        && !data.isNull("preferredHospitalId")) {

                                    stmt.setInt(6,
                                            data.getInt("preferredHospitalId"));
                                } else {
                                    stmt.setNull(6, java.sql.Types.INTEGER);
                                }

                                if (data.has("preferredDonationDate")
                                        && !data.isNull("preferredDonationDate")
                                        && !data.getString("preferredDonationDate").isBlank()) {

                                    stmt.setDate(7, Date.valueOf(
                                            data.getString("preferredDonationDate")
                                    ));
                                } else {
                                    stmt.setNull(7, java.sql.Types.DATE);
                                }

                                stmt.executeUpdate();
                            }
                        }
                    }

                    if (role.equals("RECIPIENT")) {

                        String recipientSql =
                                "INSERT INTO recipients (user_id, address) " +
                                        "VALUES (?, ?)";

                        try (PreparedStatement stmt =
                                     conn.prepareStatement(recipientSql)) {

                            stmt.setInt(1, userId);
                            stmt.setString(2,
                                    data.optString("address", null));

                            stmt.executeUpdate();
                        }
                    }

                    conn.commit();

                    result.put("success", true);
                    result.put("message", "Registration successful!");

                    if (role.equals("DONOR")) {
                        result.put("registrationStatus", "PENDING");
                        result.put("message",
                                "Account created successfully. " +
                                        "Donor approval is required before donation.");
                    }

                } catch (Exception e) {
                    conn.rollback();
                    throw e;
                } finally {
                    conn.setAutoCommit(true);
                }
            }

        } catch (Exception e) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            result.put("success", false);
            result.put("message", "Registration failed: " + e.getMessage());

            e.printStackTrace();
        }

        response.getWriter().write(result.toString());
    }
}
