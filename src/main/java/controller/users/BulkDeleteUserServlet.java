package controller.users;

import dao.UserDAO;
import util.JsonUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;

@WebServlet("/users/bulkDelete")
public class BulkDeleteUserServlet extends HttpServlet {

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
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
        if (json == null || json.trim().isEmpty()) {
            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "{\"error\":\"Request body is empty\"}"
            );
            return;
        }

        try {
            // 2️⃣ Parse IDs
            List<Integer> ids = UserDAO.parseIdsFromJson(json);

            if (ids == null || ids.isEmpty()) {
                JsonUtil.sendJsonResponse(
                        response,
                        HttpServletResponse.SC_BAD_REQUEST,
                        "{\"error\":\"No user IDs provided\"}"
                );
                return;
            }

            // 3️⃣ Validate IDs
            for (Integer id : ids) {
                if (id == null || id <= 0) {
                    JsonUtil.sendJsonResponse(
                            response,
                            HttpServletResponse.SC_BAD_REQUEST,
                            "{\"error\":\"All IDs must be positive integers\"}"
                    );
                    return;
                }
            }

            // 4️⃣ Delete users
            UserDAO userDAO = new UserDAO();
            userDAO.bulkDelete(ids);

            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_OK,
                    "{\"message\":\"Users deleted successfully\"}"
            );

        } catch (NumberFormatException e) {
            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "{\"error\":\"Invalid ID format\"}"
            );
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "{\"error\":\"Failed to delete users\"}"
            );
        }
    }
}
