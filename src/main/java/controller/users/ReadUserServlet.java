package controller.users;

import dao.UserDAO;
import model.User;
import util.JsonUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/users/read")
public class ReadUserServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1️⃣ Validate ID param
        String idParam = request.getParameter("id");

        if (idParam == null || idParam.trim().isEmpty()) {
            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "{\"error\":\"User ID is required\"}"
            );
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idParam.trim());
            if (id <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "{\"error\":\"User ID must be a positive integer\"}"
            );
            return;
        }

        // 2️⃣ Fetch user
        try {
            UserDAO userDAO = new UserDAO();
            User user = userDAO.read(id);

            if (user == null) {
                JsonUtil.sendJsonResponse(
                        response,
                        HttpServletResponse.SC_NOT_FOUND,
                        "{\"error\":\"User not found\"}"
                );
                return;
            }

            // 3️⃣ Safe JSON (escape quotes)
            String json =
                    "{"
                            + "\"id\":" + user.getId() + ","
                            + "\"name\":\"" + escape(user.getName()) + "\","
                            + "\"email\":\"" + escape(user.getEmail()) + "\""
                            + "}";

            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_OK,
                    json
            );

        } catch (Exception e) {
            e.printStackTrace();

            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "{\"error\":\"Failed to read user\"}"
            );
        }
    }

    // Prevent broken JSON if name/email contains quotes
    private String escape(String value) {
        return value == null ? "" : value.replace("\"", "\\\"");
    }
}
