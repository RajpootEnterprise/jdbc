package controller.users;

import dao.UserDAO;
import model.User;
import util.JsonUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;

@WebServlet("/users/bulkUpdate")
public class BulkUpdateUserServlet extends HttpServlet {

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1️⃣ Read request body
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }

        String json = sb.toString();
        if (json.trim().isEmpty()) {
            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "{\"error\":\"Request body is empty\"}"
            );
            return;
        }

        try {
            // 2️⃣ Parse JSON → users
            List<User> users = UserDAO.parseUsersFromJson(json);

            if (users == null || users.isEmpty()) {
                JsonUtil.sendJsonResponse(
                        response,
                        HttpServletResponse.SC_BAD_REQUEST,
                        "{\"error\":\"No users provided\"}"
                );
                return;
            }

            // 3️⃣ Validate each user
            for (User u : users) {

                if (u.getId() <= 0) {
                    JsonUtil.sendJsonResponse(
                            response,
                            HttpServletResponse.SC_BAD_REQUEST,
                            "{\"error\":\"Each user must have a valid ID\"}"
                    );
                    return;
                }

                if (u.getName() == null || u.getName().trim().isEmpty()) {
                    JsonUtil.sendJsonResponse(
                            response,
                            HttpServletResponse.SC_BAD_REQUEST,
                            "{\"error\":\"Name is required for all users\"}"
                    );
                    return;
                }

                if (u.getEmail() == null ||
                        !u.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                    JsonUtil.sendJsonResponse(
                            response,
                            HttpServletResponse.SC_BAD_REQUEST,
                            "{\"error\":\"Invalid email format in bulk update\"}"
                    );
                    return;
                }

                // normalize
                u.setName(u.getName().trim());
                u.setEmail(u.getEmail().trim());
            }

            // 4️⃣ Perform bulk update
            UserDAO userDAO = new UserDAO();
            userDAO.bulkUpdate(users);

            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_OK,
                    "{\"message\":\"Users updated successfully\"}"
            );

        } catch (Exception e) {
            e.printStackTrace();

            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "{\"error\":\"Failed to update users\"}"
            );
        }
    }
}
