package util;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

public class JsonUtil {

    private JsonUtil() {
        // Utility class
    }

    public static void sendJsonResponse(
            HttpServletResponse response,
            int statusCode,
            String json
    ) throws IOException {

        response.setContentType("application/json; charset=UTF-8");
        response.setStatus(statusCode);

        // Prevent caching of API responses
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Pragma", "no-cache");

        PrintWriter out = response.getWriter();
        out.write(json != null ? json : "{}");
        out.flush();
    }
}
