package dao;

import model.User;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    /* =======================
       SINGLE OPERATIONS
       ======================= */

    public void create(User user) throws SQLException {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        String sql = "INSERT INTO users(name, email) VALUES (?, ?)";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.executeUpdate();
        }
    }

    public User read(int id) throws SQLException {
        if (id <= 0) return null;

        String sql = "SELECT id, name, email FROM users WHERE id=?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setName(rs.getString("name"));
                    user.setEmail(rs.getString("email"));
                    return user;
                }
            }
        }
        return null;
    }

    public boolean update(User user) throws SQLException {
        if (user == null || user.getId() <= 0) {
            return false;
        }

        String sql = "UPDATE users SET name=?, email=? WHERE id=?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setInt(3, user.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        if (id <= 0) return false;

        String sql = "DELETE FROM users WHERE id=?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<User> readAll() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, name, email FROM users";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setName(rs.getString("name"));
                user.setEmail(rs.getString("email"));
                users.add(user);
            }
        }
        return users;
    }

    /* =======================
       BULK OPERATIONS (TX)
       ======================= */

    public void bulkCreate(List<User> users) throws SQLException {
        if (users == null || users.isEmpty()) return;

        String sql = "INSERT INTO users(name, email) VALUES (?, ?)";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            con.setAutoCommit(false);

            for (User u : users) {
                ps.setString(1, u.getName());
                ps.setString(2, u.getEmail());
                ps.addBatch();
            }

            ps.executeBatch();
            con.commit();

        } catch (SQLException e) {
            throw e;
        }
    }

    public void bulkUpdate(List<User> users) throws SQLException {
        if (users == null || users.isEmpty()) return;

        String sql = "UPDATE users SET name=?, email=? WHERE id=?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            con.setAutoCommit(false);

            for (User u : users) {
                if (u.getId() <= 0) continue;

                ps.setString(1, u.getName());
                ps.setString(2, u.getEmail());
                ps.setInt(3, u.getId());
                ps.addBatch();
            }

            ps.executeBatch();
            con.commit();
        }
    }

    public void bulkDelete(List<Integer> ids) throws SQLException {
        if (ids == null || ids.isEmpty()) return;

        String sql = "DELETE FROM users WHERE id=?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            con.setAutoCommit(false);

            for (Integer id : ids) {
                if (id == null || id <= 0) continue;
                ps.setInt(1, id);
                ps.addBatch();
            }

            ps.executeBatch();
            con.commit();
        }
    }

    /* =======================
       JSON HELPERS (HARDENED)
       ======================= */

    public static List<User> parseUsersFromJson(String json) {
        List<User> users = new ArrayList<>();
        if (json == null || json.trim().length() < 2) return users;

        json = json.trim();
        json = json.substring(1, json.length() - 1); // remove [ ]

        String[] objects = json.split("\\},\\s*\\{");

        for (String obj : objects) {
            obj = obj.replace("{", "").replace("}", "");

            User user = new User();
            String[] fields = obj.split(",");

            for (String field : fields) {
                String[] pair = field.split(":", 2);
                if (pair.length != 2) continue;

                String key = pair[0].replace("\"", "").trim();
                String value = pair[1].replace("\"", "").trim();

                switch (key) {
                    case "id":
                        user.setId(Integer.parseInt(value));
                        break;
                    case "name":
                        user.setName(value);
                        break;
                    case "email":
                        user.setEmail(value);
                        break;
                }
            }

            users.add(user);
        }
        return users;
    }

    public static List<Integer> parseIdsFromJson(String json) {
        List<Integer> ids = new ArrayList<>();
        if (json == null || json.trim().length() < 2) return ids;

        json = json.replace("[", "").replace("]", "");
        for (String v : json.split(",")) {
            ids.add(Integer.parseInt(v.trim()));
        }
        return ids;
    }

    public static String usersToJson(List<User> users) {
        StringBuilder sb = new StringBuilder("[");
        for (User u : users) {
            sb.append("{")
                    .append("\"id\":").append(u.getId()).append(",")
                    .append("\"name\":\"").append(u.getName()).append("\",")
                    .append("\"email\":\"").append(u.getEmail()).append("\"")
                    .append("},");
        }
        if (!users.isEmpty()) sb.deleteCharAt(sb.length() - 1);
        sb.append("]");
        return sb.toString();
    }
}
