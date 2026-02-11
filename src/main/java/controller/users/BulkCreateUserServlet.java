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

@WebServlet("/users/bulkCreate")
public class BulkCreateUserServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        StringBuilder sb = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;

        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }

        String json = sb.toString();
        if (json.trim().isEmpty()) {
            JsonUtil.sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"error\":\"Request body is empty\"}");
            return;
        }

        try {
            List<User> users = UserDAO.parseUsersFromJson(json);

            if (users.isEmpty()) {
                JsonUtil.sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                        "{\"error\":\"No users provided\"}");
                return;
            }

            UserDAO userDAO = new UserDAO();
            userDAO.bulkCreate(users);

            JsonUtil.sendJsonResponse(response, HttpServletResponse.SC_CREATED,
                    "{\"message\":\"Users created successfully\"}");

        } catch (Exception e) {
            JsonUtil.sendJsonResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "{\"error\":\"Failed to create users\"}");
        }
    }
}
