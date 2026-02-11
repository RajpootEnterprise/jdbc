package controller.users;

import dao.UserDAO;
import util.JsonUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/users/delete")
public class DeleteUserServlet extends HttpServlet {

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1️⃣ Validate ID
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

        try {
            UserDAO userDAO = new UserDAO();

            // 2️⃣ Check existence
            if (userDAO.read(id) == null) {
                JsonUtil.sendJsonResponse(
                        response,
                        HttpServletResponse.SC_NOT_FOUND,
                        "{\"error\":\"User not found\"}"
                );
                return;
            }

            // 3️⃣ Delete user
            boolean deleted = userDAO.delete(id);
            if (!deleted) {
                JsonUtil.sendJsonResponse(
                        response,
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "{\"error\":\"Delete failed\"}"
                );
                return;
            }

            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_OK,
                    "{\"message\":\"User deleted successfully\"}"
            );

        } catch (Exception e) {
            e.printStackTrace();

            JsonUtil.sendJsonResponse(
                    response,
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "{\"error\":\"Failed to delete user\"}"
            );
        }
    }
}
