package com.example.city_bookshop.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import com.example.city_bookshop.model.User;
import com.example.city_bookshop.util.FileHandler;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Please enter username and password!");
            return;
        }

        try {
            User user = FileHandler.authenticateUser(username, password);

            if (user != null) {
                String role = user.getRole();
                Stage stage = (Stage) usernameField.getScene().getWindow();

                if (role.equals("Manager")) {
                    loadManagerPanel(stage, user);
                } else {
                    loadCashierPanel(stage, user);
                }
            } else {
                showAlert("Error", "Invalid username or password!");
            }
        } catch (Exception e) {
            showAlert("Error", "Login failed: " + e.getMessage());
        }
    }

    private void loadManagerPanel(Stage stage, User user) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/example/city_bookshop/manager.fxml")
        );
        Scene scene = new Scene(loader.load());

        ManagerController controller = loader.getController();
        controller.setCurrentUser(user);

        stage.setScene(scene);
        stage.setTitle("City Bookshop - Manager Panel");
        stage.show();
    }

    private void loadCashierPanel(Stage stage, User user) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/example/city_bookshop/cashier.fxml")
        );
        Scene scene = new Scene(loader.load());

        CashierController controller = loader.getController();
        controller.setCurrentUser(user);

        stage.setScene(scene);
        stage.setTitle("City Bookshop - Cashier Panel");
        stage.show();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}