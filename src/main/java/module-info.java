module com.example.restaurantpos {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.restaurantpos to javafx.fxml;
    exports com.example.restaurantpos;
}