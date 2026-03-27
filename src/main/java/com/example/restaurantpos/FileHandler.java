package com.example.restaurantpos;

import java.io.*;
import java.time.format.DateTimeFormatter;

public class FileHandler {
    private static final String FILE_PATH = "orders.txt";

    public static void saveOrder(MainController.Order order) {
        try (FileWriter fw = new FileWriter(FILE_PATH, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            out.println("==========================================");
            out.println("         POOTJIES RESTAURANT");
            out.println("==========================================");
            out.println("Date: " + order.getTimestamp().format(formatter));
            out.println("------------------------------------------");
            out.println("ITEMS ORDERED:");
            out.println();

            for (MainController.FoodItem item : order.getItems()) {
                out.printf("%-25s M%.2f%n", item.getName(), item.getPrice());
            }

            out.println();
            out.println("------------------------------------------");
            out.printf("Subtotal:          M%.2f%n", order.getSubtotal());
            out.printf("Tax (10%%):         M%.2f%n", order.getTax());
            out.printf("TOTAL:             M%.2f%n", order.getTotal());
            out.printf("Cash Paid:         M%.2f%n", order.getCashPaid());
            out.printf("Change:            M%.2f%n", order.getChange());
            out.println("==========================================");
            out.println();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String viewAllOrders() {
        StringBuilder allOrders = new StringBuilder();
        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return "No orders found. Start by saving an order!";
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                allOrders.append(line).append("\n");
            }
        } catch (IOException e) {
            return "Error reading orders file.";
        }

        return allOrders.length() > 0 ? allOrders.toString() : "No orders found.";
    }
}