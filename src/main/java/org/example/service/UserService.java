package org.example.service;

import org.example.entity.Coffee;
import org.example.entity.Order;
import org.example.entity.User;
import org.example.repository.UserRepository;

import java.util.List;

public class UserService {
    public static final UserService Instance = new UserService();

    private final UserRepository userRepository = UserRepository.Instance;
    List<User> getAllUsers() {
        return userRepository.getAllUsers();
    }

    User getUserById(long id) {
        return userRepository.getUser(id);
    }

    List<User> getUsersByMostOrderedCoffee(Coffee coffee) {
        return userRepository.getUsersByOrderedCoffee(coffee.getId());
    }

    public User getUserByUserName(String name) {
        return userRepository.getUserByUserName(name);
    }

    public User getOrCreateUserByUserName(String name) {
        User user = getUserByUserName(name);
        if (user == null) {
            user = new User();
            user.setName(name);
             user = userRepository.save(user);
        }
        return user;
    }

    //Optional: Get the user who ordered the most of a specific coffee
    public User getUserWhoOrderedMost(Coffee coffee) {
        if (coffee == null) {
            return null;
        }

        List<Order> ordersByCoffee = OrderService.Instance.getOrdersByCoffee(coffee);
        if (ordersByCoffee.isEmpty()) {
            return null;
        }

        return getAllUsers().stream()
                .max(java.util.Comparator.comparingLong(user ->
                        ordersByCoffee.stream().filter(order -> order.getUserId().equals(user.getId())).count()))
                .orElse(null);
    }
}
