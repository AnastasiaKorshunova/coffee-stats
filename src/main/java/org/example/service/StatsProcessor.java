package org.example.service;

import org.example.dto.CoffeeStats;
import org.example.entity.Coffee;
import org.example.entity.User;

import java.util.List;
import java.util.Map;

public class StatsProcessor {

    abstract static class StatCalculator implements Runnable {

        abstract String getName();

    }

    public static StatsProcessor Instance = new StatsProcessor();


    private final Map<Integer, StatCalculator> stats = Map.of(
            1, new StatCalculator() {
                @Override
                String getName() {
                    return "Most popular coffee";
                }

                @Override
                public void run() {
                    CoffeeStats mostPopularCoffee = CoffeService.Instance.getMostPopularCoffee();
                    if (mostPopularCoffee == null) {
                        System.out.println("No orders yet.");
                        return;
                    }
                    System.out.println("Most popular coffee: " + formatCoffee(mostPopularCoffee.getCoffee()) +
                            " with " + mostPopularCoffee.getTotalOrders() + " orders");
                }
            },
            2, new StatCalculator() {
                @Override
                String getName() {
                    return "Least popular coffee";
                }

                @Override
                public void run() {
                    CoffeeStats leastPopularCoffee = CoffeService.Instance.getLeastPopularCoffee();
                    if (leastPopularCoffee == null) {
                        System.out.println("No orders yet.");
                        return;
                    }
                    System.out.println("Least popular coffee: " + formatCoffee(leastPopularCoffee.getCoffee()) +
                            " with " + leastPopularCoffee.getTotalOrders() + " orders");
                }
            },
            3, new StatCalculator() {
                @Override
                String getName() {
                    return "Most revenue generating coffee";
                }

                @Override
                public void run() {
                    CoffeeStats mostRevenueCoffee = CoffeService.Instance.getMostRevenueGeneratingCoffee();
                    if (mostRevenueCoffee == null) {
                        System.out.println("No orders yet.");
                        return;
                    }
                    System.out.println("Most revenue generating coffee: " + formatCoffee(mostRevenueCoffee.getCoffee()) +
                            " with revenue $" + mostRevenueCoffee.getRevenue());
                }
            },
            4, new StatCalculator() {
                @Override
                String getName() {
                    return "Users who ordered most popular coffee";
                }

                @Override
                public void run() {
                    CoffeeStats mostPopularCoffee = CoffeService.Instance.getMostPopularCoffee();
                    if (mostPopularCoffee == null) {
                        System.out.println("No orders yet.");
                        return;
                    }
                    List<User> usersByMostOrderedCoffee = UserService.Instance.getUsersByMostOrderedCoffee(mostPopularCoffee.getCoffee());
                    System.out.println("Users who ordered most popular coffee: " + usersByMostOrderedCoffee);
                }
            },
            5, new StatCalculator() {
                @Override
                String getName() {
                    return "Users who ordered least popular coffee";
                }

                @Override
                public void run() {
                    CoffeeStats leastPopularCoffee = CoffeService.Instance.getLeastPopularCoffee();
                    if (leastPopularCoffee == null) {
                        System.out.println("No orders yet.");
                        return;
                    }
                    List<User> usersByMostOrderedCoffee = UserService.Instance.getUsersByMostOrderedCoffee(leastPopularCoffee.getCoffee());
                    System.out.println("Users who ordered least popular coffee: " + usersByMostOrderedCoffee);
                }
            },
            6, new StatCalculator() {
                @Override
                String getName() {
                    return "Total orders";
                }

                @Override
                public void run() {
                    System.out.println("Total orders: " + OrderService.Instance.getOrdersCount());
                }
            },
            7, new StatCalculator() {
                @Override
                String getName() {
                    return "Total revenue";
                }

                @Override
                public void run() {
                    System.out.println("Total revenue: " + OrderService.Instance.getTotalRevenue());
                }
            },
            8, new StatCalculator() {
                @Override
                String getName() {
                    return "User Who Ordered the most Least Popular Coffee";
                }

                @Override
                public void run() {
                    CoffeeStats leastPopularCoffee = CoffeService.Instance.getLeastPopularCoffee();
                    if (leastPopularCoffee == null) {
                        System.out.println("No orders yet.");
                        return;
                    }
                    User user = UserService.Instance.getUserWhoOrderedMost(leastPopularCoffee.getCoffee());
                    System.out.println("User who ordered least popular coffee most often: " + user);
                }
            });

private String formatCoffee(Coffee coffee) {
    if (coffee == null) {
        return "N/A";
    }
    return coffee.getName() + " ($" + coffee.getPrice() + ")";
}

public void printStatsMenu() {
    System.out.println("Stats Menu:");
    stats.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(entry -> System.out.println(entry.getKey() + ". " + entry.getValue().getName()));
}

public void showStats(int statId) {
    StatCalculator statCalculator = stats.get(statId);
    if (statCalculator != null) {
        statCalculator.run();
    } else {
        System.out.println("Invalid choice");
    }
}

}
