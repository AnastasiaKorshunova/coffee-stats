package org.example.repository;

import org.example.entity.User;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    public static final UserRepository Instance = new UserRepository();
    private DataSource dataSource = DataSourceProvider.Instance.getDataSource();

    public int getTotalUsers() {
        String sql = "SELECT COUNT(*) FROM users";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get total users", e);
        }

        return 0;
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, name FROM users";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setName(rs.getString("name"));
                users.add(user);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get all users", e);
        }

        return users;
    }

    public User getUser(long id) {
        String sql = "SELECT id, name FROM users WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getLong("id"));
                    user.setName(rs.getString("name"));
                    return user;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get user by id: " + id, e);
        }

        return null;
    }


    public List<User> getUsersByOrderedCoffee(Long coffeeId) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT DISTINCT u.id, u.name " +
                     "FROM users u " +
                     "JOIN orders o ON u.id = o.user_id " +
                     "JOIN order_items oi ON o.id = oi.order_id " +
                     "WHERE oi.coffee_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, coffeeId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    User user = new User();
                    user.setId(rs.getLong("id"));
                    user.setName(rs.getString("name"));
                    users.add(user);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get users by ordered coffee: " + coffeeId, e);
        }

        return users;
    }

    public User getUserByUserName(String name) {
        String sql = "SELECT id, name FROM users WHERE name = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getLong("id"));
                    user.setName(rs.getString("name"));
                    return user;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get user by name: " + name, e);
        }

        return null;
    }

    public User save(User user) {
        String sql = "INSERT INTO users(name) VALUES (?) RETURNING id";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getName());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    user.setId(rs.getLong("id"));
                    return user;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save user: " + user.getName(), e);
        }

        return null;
    }
}
