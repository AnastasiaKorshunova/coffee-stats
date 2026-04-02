package org.example;

import org.example.service.OrderProcessor;
import org.example.service.StatsProcessor;

import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        System.out.println("Hello at Java Coffee!");
        System.out.println("Available commands:");
        System.out.println("To see the menu write: menu");
        System.out.println("To do order write: order followed by coffee ids and your name. For example: order 1 2 3 Viktor");
        System.out.println("To see stats list write: stats list");
        System.out.println("To see stats by id write: stats followed by space and stat id. For example: stats 1");
        System.out.println("To exit write: exit");


        boolean isRunning = true;
        Scanner scanner = new Scanner(System.in);
        while (isRunning) {

            if (!scanner.hasNextLine()) {
                break;
            }
            String command = scanner.nextLine().trim();
            if (command.isBlank()) {
                continue;
            }

            if (command.equals("menu")) {
                System.out.println("Showing menu...");
                OrderProcessor.Instance.printMenu();

            } else if (command.startsWith("order ")) {
                // format: order 1 3 5 6 Viktor
                // last token is the name, all tokens in between are coffee ids
                String[] parts = command.substring("order ".length()).trim().split("\\s+");
                if (parts.length < 2) {
                    System.out.println("Invalid order format. Example: order 1 3 5 Viktor");
                } else {
                    String name = parts[parts.length - 1];
                    if (name.matches("\\d+")) {
                        System.out.println("Invalid order format. Last value must be a name, not a number.");
                        continue;
                    }
                    String[] idTokens = java.util.Arrays.copyOf(parts, parts.length - 1);
                    System.out.println("Ordering coffee...");
                    try {
                        OrderProcessor.Instance.doOrder(name, idTokens);
                    } catch (RuntimeException e) {
                        System.out.println("Failed to create order: " + e.getMessage());
                    }
                }

            } else if (command.equals("stats list")) {
                System.out.println("Showing stats list...");
                StatsProcessor.Instance.printStatsMenu();

            } else if (command.startsWith("stats ")) {
                // format: stats 1
                String idPart = command.substring("stats ".length()).trim();
                try {
                    int statId = Integer.parseInt(idPart);
                    System.out.println("Showing stats...");
                    StatsProcessor.Instance.showStats(statId);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid stats id: " + idPart);
                }

            } else if (command.equals("exit")) {
                System.out.println("Exiting...");
                isRunning = false;

            } else {
                System.out.println("Unknown command. Please try again.");
            }
        }
    }
}
