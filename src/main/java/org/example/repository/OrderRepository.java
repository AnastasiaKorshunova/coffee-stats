package org.example.repository;

import org.example.entity.Coffee;
import org.example.entity.Order;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderRepository {
    public static final OrderRepository Instance = new OrderRepository();
    private DataSource dataSource = DataSourceProvider.Instance.getDataSource();
    private CoffeeRepository coffeeRepository = CoffeeRepository.Instance;

    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT id, user_id, total_price, created_at FROM orders";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Order order = new Order();
                order.setId(rs.getLong("id"));
                order.setUserId(rs.getLong("user_id"));
                order.setTotalPrice(rs.getDouble("total_price"));
                order.setCreatedAt(rs.getTimestamp("created_at").toInstant());
                order.setItems(getOrderItems(order.getId()));
                orders.add(order);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get all orders", e);
        }

        return orders;
    }

    public void save(Order order) {
        Connection conn = null;
        try {
            conn = dataSource.getConnection();
            conn.setAutoCommit(false);

            // Calculate total price
            double totalPrice = order.getItems().stream()
                    .mapToDouble(Coffee::getPrice)
                    .sum();

            // Insert order
            String orderSql = "INSERT INTO orders(user_id, total_price, created_at) VALUES (?, ?, ?) RETURNING id";
            PreparedStatement orderStmt = conn.prepareStatement(orderSql);
            orderStmt.setLong(1, order.getUserId());
            orderStmt.setDouble(2, totalPrice);
            orderStmt.setTimestamp(3, Timestamp.from(order.getCreatedAt()));

            ResultSet rs = orderStmt.executeQuery();
            if (rs.next()) {
                long orderId = rs.getLong("id");
                order.setId(orderId);
                order.setTotalPrice(totalPrice);
            }
            rs.close();
            orderStmt.close();

            // Insert order items
            String itemSql = "INSERT INTO order_items(order_id, coffee_id) VALUES (?, ?)";
            PreparedStatement itemStmt = conn.prepareStatement(itemSql);
            for (Coffee coffee : order.getItems()) {
                itemStmt.setLong(1, order.getId());
                itemStmt.setLong(2, coffee.getId());
                itemStmt.executeUpdate();
            }
            itemStmt.close();

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new RuntimeException("Failed to rollback transaction", ex);
                }
            }
            throw new RuntimeException("Failed to save order", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    throw new RuntimeException("Failed to reset connection", e);
                }
            }
        }
    }

    public long getCount() {
        String sql = "SELECT COUNT(*) FROM orders";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get order count", e);
        }

        return 0;
    }

    public Order getOrder(long id) {
        String sql = "SELECT id, user_id, total_price, created_at FROM orders WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Order order = new Order();
                    order.setId(rs.getLong("id"));
                    order.setUserId(rs.getLong("user_id"));
                    order.setTotalPrice(rs.getDouble("total_price"));
                    order.setCreatedAt(rs.getTimestamp("created_at").toInstant());
                    order.setItems(getOrderItems(order.getId()));
                    return order;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get order by id: " + id, e);
        }

        return null;
    }

    public List<Order> getOrdersByCoffeeId(Long coffeeId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT DISTINCT o.id, o.user_id, o.total_price, o.created_at " +
                     "FROM orders o " +
                     "JOIN order_items oi ON o.id = oi.order_id " +
                     "WHERE oi.coffee_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, coffeeId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order();
                    order.setId(rs.getLong("id"));
                    order.setUserId(rs.getLong("user_id"));
                    order.setTotalPrice(rs.getDouble("total_price"));
                    order.setCreatedAt(rs.getTimestamp("created_at").toInstant());
                    order.setItems(getOrderItems(order.getId()));
                    orders.add(order);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get orders by coffee id: " + coffeeId, e);
        }

        return orders;
    }

    private List<Coffee> getOrderItems(Long orderId) {
        List<Coffee> coffees = new ArrayList<>();
        String sql = "SELECT c.id, c.name, c.price " +
                     "FROM coffee c " +
                     "JOIN order_items oi ON c.id = oi.coffee_id " +
                     "WHERE oi.order_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Coffee coffee = new Coffee(
                        rs.getString("name"),
                        rs.getDouble("price"),
                        0
                    );
                    coffee.setId(rs.getLong("id"));
                    coffees.add(coffee);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get order items for order: " + orderId, e);
        }

        return coffees;
    }

    public Double getTotalRevenue() {
        String sql = "SELECT SUM(total_price) FROM orders";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get total revenue", e);
        }

        return 0.0;
    }
}
