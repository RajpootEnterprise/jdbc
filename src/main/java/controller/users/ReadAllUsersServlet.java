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
import java.util.List;

@WebServlet("/users/readAll")
public class ReadAllUsersServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            UserDAO userDAO = new UserDAO();
            List<User> users = userDAO.readAll();

            // Always return valid JSON array
            String json = UserDAO.usersToJson(users);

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
                    "{\"error\":\"Failed to fetch users\"}"
            );
        }
    }
}
