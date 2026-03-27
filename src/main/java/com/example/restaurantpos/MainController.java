package com.example.restaurantpos;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.geometry.Pos;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML private Label timeLabel;
    @FXML private TextArea receiptArea;
    @FXML private Label subtotalLabel, taxLabel, totalLabel, changeLabel;
    @FXML private TextField cashField;

    @FXML private CheckBox dinner1, dinner2, dinner3, dinner4;
    @FXML private RadioButton dessert1, dessert2, dessert3, dessert4;
    @FXML private MenuButton drinksMenu;
    @FXML private MenuItem drink1, drink2, drink3, drink4;
    @FXML private Label selectedDrinkLabel;
    @FXML private Button resetBtn, calculateBtn, saveBtn, exitBtn, changeBtn, viewOrdersBtn;

    private Order currentOrder;
    private ToggleGroup dessertGroup;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        currentOrder = new Order();

        dessertGroup = new ToggleGroup();
        dessert1.setToggleGroup(dessertGroup);
        dessert2.setToggleGroup(dessertGroup);
        dessert3.setToggleGroup(dessertGroup);
        dessert4.setToggleGroup(dessertGroup);

        setupMenuItems();

        setupListeners();

        startTimeUpdate();
    }

    private void setupMenuItems() {
        dinner1.setUserData(new FoodItem("Rice + Beef", 19.99, "Dinner"));
        dinner2.setUserData(new FoodItem("Rice + Chicken", 29.99, "Dinner"));
        dinner3.setUserData(new FoodItem("Macaroni + Beef", 35.99, "Dinner"));
        dinner4.setUserData(new FoodItem("Macaroni + Chicken", 39.99, "Dinner"));

        dessert1.setUserData(new FoodItem("Custard and Jelly", 11.99, "Dessert"));
        dessert2.setUserData(new FoodItem("Chocolate Cake Slice", 7.99, "Dessert"));
        dessert3.setUserData(new FoodItem("Cupcakes", 5.99, "Dessert"));
        dessert4.setUserData(new FoodItem("Ice Cream", 6.99, "Dessert"));

        drink1.setUserData(new FoodItem("Wine", 10.00, "Drinks"));
        drink2.setUserData(new FoodItem("Beer", 25.00, "Drinks"));
        drink3.setUserData(new FoodItem("Soda", 16.00, "Drinks"));
        drink4.setUserData(new FoodItem("Juice", 16.50, "Drinks"));

        drink1.setOnAction(e -> selectDrink((FoodItem)drink1.getUserData()));
        drink2.setOnAction(e -> selectDrink((FoodItem)drink2.getUserData()));
        drink3.setOnAction(e -> selectDrink((FoodItem)drink3.getUserData()));
        drink4.setOnAction(e -> selectDrink((FoodItem)drink4.getUserData()));
    }

    private void selectDrink(FoodItem drink) {
        selectedDrinkLabel.setText(drink.getName() + " - M" + drink.getPrice());
        currentOrder.addItem(drink);
        updateOrder();
    }

    private void setupListeners() {
        dinner1.setOnAction(e -> handleItemSelection(dinner1));
        dinner2.setOnAction(e -> handleItemSelection(dinner2));
        dinner3.setOnAction(e -> handleItemSelection(dinner3));
        dinner4.setOnAction(e -> handleItemSelection(dinner4));

        dessert1.setOnAction(e -> handleDessertSelection());
        dessert2.setOnAction(e -> handleDessertSelection());
        dessert3.setOnAction(e -> handleDessertSelection());
        dessert4.setOnAction(e -> handleDessertSelection());

        cashField.textProperty().addListener((observable, oldValue, newValue) -> {
            calculateChange();
        });
    }

    private void handleItemSelection(CheckBox checkBox) {
        if (checkBox.isSelected()) {
            currentOrder.addItem((FoodItem) checkBox.getUserData());
        } else {
            currentOrder.removeItem((FoodItem) checkBox.getUserData());
        }
        updateOrder();
    }

    private void handleDessertSelection() {
        ArrayList<FoodItem> itemsToRemove = new ArrayList<>();
        for (FoodItem item : currentOrder.getItems()) {
            if (item.getCategory().equals("Dessert")) {
                itemsToRemove.add(item);
            }
        }
        for (FoodItem item : itemsToRemove) {
            currentOrder.removeItem(item);
        }

        RadioButton selected = (RadioButton) dessertGroup.getSelectedToggle();
        if (selected != null) {
            currentOrder.addItem((FoodItem) selected.getUserData());
        }
        updateOrder();
    }

    private void updateOrder() {
        updateTotals();
        updateReceipt();
    }

    private void updateTotals() {
        subtotalLabel.setText(String.format("M%.2f", currentOrder.getSubtotal()));
        taxLabel.setText(String.format("M%.2f", currentOrder.getTax()));
        totalLabel.setText(String.format("M%.2f", currentOrder.getTotal()));
    }

    private void updateReceipt() {
        StringBuilder receipt = new StringBuilder();
        receipt.append("=================================\n");
        receipt.append("     POOTJIES RESTAURANT\n");
        receipt.append("=================================\n");
        receipt.append("Time: ").append(getCurrentTime()).append("\n");
        receipt.append("---------------------------------\n");
        receipt.append("ITEMS ORDERED:\n\n");

        for (FoodItem item : currentOrder.getItems()) {
            receipt.append(String.format("%-20s M%.2f\n", item.getName(), item.getPrice()));
        }

        receipt.append("\n---------------------------------\n");
        receipt.append(String.format("Subtotal: M%.2f\n", currentOrder.getSubtotal()));
        receipt.append(String.format("Tax (10%%): M%.2f\n", currentOrder.getTax()));
        receipt.append(String.format("TOTAL: M%.2f\n", currentOrder.getTotal()));

        if (currentOrder.getCashPaid() > 0) {
            receipt.append(String.format("Cash Paid: M%.2f\n", currentOrder.getCashPaid()));
            receipt.append(String.format("Change: M%.2f\n", currentOrder.getChange()));
        }

        receipt.append("=================================");

        receiptArea.setText(receipt.toString());
    }

    @FXML
    private void calculateChange() {
        try {
            if (!cashField.getText().isEmpty()) {
                double cash = Double.parseDouble(cashField.getText());
                currentOrder.setPayment(cash);
                changeLabel.setText(String.format("M%.2f", currentOrder.getChange()));
                updateReceipt();
            }
        } catch (NumberFormatException e) {
            changeLabel.setText("Invalid amount");
        }
    }

    @FXML
    private void handleReset() {
        dinner1.setSelected(false);
        dinner2.setSelected(false);
        dinner3.setSelected(false);
        dinner4.setSelected(false);

        dessertGroup.selectToggle(null);
        selectedDrinkLabel.setText("No drink selected");

        cashField.clear();
        currentOrder = new Order();

        subtotalLabel.setText("M0.00");
        taxLabel.setText("M0.00");
        totalLabel.setText("M0.00");
        changeLabel.setText("M0.00");
        receiptArea.clear();
    }

    @FXML
    private void handleSave() {
        if (currentOrder.getItems().isEmpty()) {
            showAlert("No Items", "Please select items to order");
            return;
        }

        if (currentOrder.getCashPaid() <= 0) {
            showAlert("Payment Required", "Please enter cash paid amount");
            return;
        }

        FileHandler.saveOrder(currentOrder);
        showAlert("Success", "Order saved to orders.txt");
        handleReset();
    }

    @FXML
    private void handleViewOrders() {
        String allOrders = FileHandler.viewAllOrders();


        Stage ordersStage = new Stage();
        ordersStage.setTitle("All Orders - POOTJIES RESTAURANT");

        TextArea ordersArea = new TextArea(allOrders);
        ordersArea.setEditable(false);
        ordersArea.setPrefSize(700, 500);
        ordersArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 12px; -fx-control-inner-background: #1e1e1e; -fx-text-fill: #00ff00;");

        Button closeBtn = new Button("CLOSE");
        closeBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 10 20;");
        closeBtn.setOnAction(e -> ordersStage.close());

        VBox vbox = new VBox(10, ordersArea, closeBtn);
        vbox.setStyle("-fx-padding: 20; -fx-background-color: #2b2b2b;");
        vbox.setAlignment(Pos.CENTER);

        Scene scene = new Scene(vbox, 750, 600);
        ordersStage.setScene(scene);
        ordersStage.show();
    }

    @FXML
    private void handleExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Exit");
        alert.setHeaderText("Exit Application");
        alert.setContentText("Are you sure you want to exit?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                System.exit(0);
            }
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String getCurrentTime() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    private void startTimeUpdate() {
        Thread timeThread = new Thread(() -> {
            while (true) {
                try {
                    javafx.application.Platform.runLater(() -> {
                        timeLabel.setText(getCurrentTime());
                    });
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });
        timeThread.setDaemon(true);
        timeThread.start();
    }

    public static class FoodItem {
        private String name;
        private double price;
        private String category;

        public FoodItem(String name, double price, String category) {
            this.name = name;
            this.price = price;
            this.category = category;
        }

        public String getName() { return name; }
        public double getPrice() { return price; }
        public String getCategory() { return category; }
    }

    public static class Order {
        private ArrayList<FoodItem> items;
        private double subtotal;
        private double tax;
        private double total;
        private double cashPaid;
        private double change;
        private LocalDateTime timestamp;

        public Order() {
            items = new ArrayList<>();
            subtotal = 0.0;
            tax = 0.0;
            total = 0.0;
            cashPaid = 0.0;
            change = 0.0;
            timestamp = LocalDateTime.now();
        }

        public void addItem(FoodItem item) {
            items.add(item);
            subtotal += item.getPrice();
            calculateTotals();
        }

        public void removeItem(FoodItem item) {
            items.remove(item);
            subtotal -= item.getPrice();
            calculateTotals();
        }

        private void calculateTotals() {
            tax = subtotal * 0.1;
            total = subtotal + tax;
        }

        public void setPayment(double cash) {
            this.cashPaid = cash;
            this.change = cash - total;
        }

        public ArrayList<FoodItem> getItems() { return items; }
        public double getSubtotal() { return subtotal; }
        public double getTax() { return tax; }
        public double getTotal() { return total; }
        public double getCashPaid() { return cashPaid; }
        public double getChange() { return change; }
        public LocalDateTime getTimestamp() { return timestamp; }
    }
}