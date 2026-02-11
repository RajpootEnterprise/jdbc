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

@WebServlet("/users/create")
public class CreateUserServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1️⃣ Read parameters
        String name = request.getParameter("name");
        String email = request.getParameter("email");

        // 2️⃣ Validate name
        if (name == null || name.trim().isEmpty()) {
            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "{\"error\":\"Name is required\"}"
            );
            return;
        }

        // 3️⃣ Validate email
        if (email == null || email.trim().isEmpty()) {
            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "{\"error\":\"Email is required\"}"
            );
            return;
        }

        // simple & safe email regex (matches frontend)
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "{\"error\":\"Invalid email format\"}"
            );
            return;
        }

        // 4️⃣ Create User object
        User user = new User();
        user.setName(name.trim());
        user.setEmail(email.trim());

        // 5️⃣ Persist
        try {
            UserDAO userDAO = new UserDAO();
            userDAO.create(user);

            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_CREATED,
                    "{\"message\":\"User created successfully\"}"
            );

        } catch (Exception e) {
            e.printStackTrace(); // helpful during development

            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "{\"error\":\"Failed to create user\"}"
            );
        }
    }
}
