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

@WebServlet("/users/update")
public class UpdateUserServlet extends HttpServlet {

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ✅ Read FORM parameters (works with PUT + URLSearchParams)
        String idParam = request.getParameter("id");
        String name = request.getParameter("name");
        String email = request.getParameter("email");

        // 1️⃣ Validate ID
        if (idParam == null || idParam.trim().isEmpty()) {
            JsonUtil.sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"error\":\"User ID is required\"}");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idParam.trim());
            if (id <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JsonUtil.sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"error\":\"User ID must be a positive integer\"}");
            return;
        }

        // 2️⃣ Validate name
        if (name == null || name.trim().isEmpty()) {
            JsonUtil.sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"error\":\"Name is required\"}");
            return;
        }

        // 3️⃣ Validate email
        if (email == null || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            JsonUtil.sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"error\":\"Invalid email format\"}");
            return;
        }

        try {
            UserDAO userDAO = new UserDAO();

            // 4️⃣ Check existence
            if (userDAO.read(id) == null) {
                JsonUtil.sendJsonResponse(response, HttpServletResponse.SC_NOT_FOUND,
                        "{\"error\":\"User not found\"}");
                return;
            }

            // 5️⃣ Update user
            User user = new User();
            user.setId(id);
            user.setName(name.trim());
            user.setEmail(email.trim());

            boolean updated = userDAO.update(user);
            if (!updated) {
                JsonUtil.sendJsonResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "{\"error\":\"Update failed\"}");
                return;
            }

            JsonUtil.sendJsonResponse(response, HttpServletResponse.SC_OK,
                    "{\"message\":\"User updated successfully\"}");

        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.sendJsonResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "{\"error\":\"Failed to update user\"}");
        }
    }
}
