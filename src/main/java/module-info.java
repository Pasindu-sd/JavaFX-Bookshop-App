module com.example.city_bookshop {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.city_bookshop to javafx.fxml;
    opens com.example.city_bookshop.controller to javafx.fxml;
    opens com.example.city_bookshop.model to javafx.fxml;
    opens com.example.city_bookshop.util to javafx.fxml;

    exports com.example.city_bookshop;
    exports com.example.city_bookshop.controller;
    exports com.example.city_bookshop.model;
    exports com.example.city_bookshop.util;
}