package org.example.repository;

import org.example.dto.CoffeeStats;
import org.example.entity.Coffee;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CoffeeRepository {
    public static final CoffeeRepository Instance = new CoffeeRepository();
    private DataSource dataSource = DataSourceProvider.Instance.getDataSource();

    public List<Coffee> getAllCoffees() {
        List<Coffee> coffees = new ArrayList<>();
        String sql = "SELECT id, name, price FROM coffee";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Coffee coffee = new Coffee(
                    rs.getString("name"),
                    rs.getDouble("price"),
                    0
                );
                coffee.setId(rs.getLong("id"));
                coffees.add(coffee);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get all coffees", e);
        }

        return coffees;
    }

    public Coffee getCoffeById(long id) {
        String sql = "SELECT id, name, price FROM coffee WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Coffee coffee = new Coffee(
                        rs.getString("name"),
                        rs.getDouble("price"),
                        0
                    );
                    coffee.setId(rs.getLong("id"));
                    return coffee;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get coffee by id: " + id, e);
        }

        return null;
    }

    public CoffeeStats getMosPopularCoffee() {
        String sql = "SELECT c.id, c.name, c.price, COUNT(oi.coffee_id) AS order_count " +
                     "FROM coffee c " +
                     "JOIN order_items oi ON c.id = oi.coffee_id " +
                     "GROUP BY c.id, c.name, c.price " +
                     "ORDER BY order_count DESC " +
                     "LIMIT 1";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                Coffee coffee = new Coffee(
                    rs.getString("name"),
                    rs.getDouble("price"),
                    0
                );
                coffee.setId(rs.getLong("id"));

                CoffeeStats stats = new CoffeeStats();
                stats.setCoffee(coffee);
                stats.setTotalOrders(rs.getLong("order_count"));
                return stats;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get most popular coffee", e);
        }

        return null;
    }

    public CoffeeStats getLeastPopularCoffee() {
        String sql = "SELECT c.id, c.name, c.price, COUNT(oi.coffee_id) AS order_count " +
                     "FROM coffee c " +
                     "JOIN order_items oi ON c.id = oi.coffee_id " +
                     "GROUP BY c.id, c.name, c.price " +
                     "ORDER BY order_count ASC " +
                     "LIMIT 1";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                Coffee coffee = new Coffee(
                    rs.getString("name"),
                    rs.getDouble("price"),
                    0
                );
                coffee.setId(rs.getLong("id"));

                CoffeeStats stats = new CoffeeStats();
                stats.setCoffee(coffee);
                stats.setTotalOrders(rs.getLong("order_count"));
                return stats;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get least popular coffee", e);
        }

        return null;
    }

    //Optionally implement this method to return the coffee that generated the most revenue
    public CoffeeStats getMostRevenueGeneratingCoffee() {
        String sql = "SELECT c.id, c.name, c.price, SUM(c.price) AS total_revenue " +
                     "FROM coffee c " +
                     "JOIN order_items oi ON c.id = oi.coffee_id " +
                     "GROUP BY c.id, c.name, c.price " +
                     "ORDER BY total_revenue DESC " +
                     "LIMIT 1";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                Coffee coffee = new Coffee(
                    rs.getString("name"),
                    rs.getDouble("price"),
                    0
                );
                coffee.setId(rs.getLong("id"));

                CoffeeStats stats = new CoffeeStats();
                stats.setCoffee(coffee);
                stats.setRevenue(rs.getDouble("total_revenue"));
                return stats;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get most revenue generating coffee", e);
        }

        return null;
    }
}
