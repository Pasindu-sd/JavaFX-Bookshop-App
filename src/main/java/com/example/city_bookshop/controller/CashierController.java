package com.example.city_bookshop.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import com.example.city_bookshop.model.Book;
import com.example.city_bookshop.model.User;
import com.example.city_bookshop.util.FileHandler;
import java.util.List;

public class CashierController {

    @FXML private TableView<Book> bookTable;
    @FXML private TableColumn<Book, Integer> idColumn;
    @FXML private TableColumn<Book, String> nameColumn;
    @FXML private TableColumn<Book, String> categoryColumn;
    @FXML private TableColumn<Book, Double> priceColumn;
    @FXML private TextField searchField;
    @FXML private Label welcomeLabel;
    @FXML private Label statusLabel;

    private User currentUser;
    private ObservableList<Book> bookData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Setup table columns
        idColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getId()).asObject());
        nameColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getName()));
        categoryColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCategory()));
        priceColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getPrice()).asObject());

        // Format price column
        priceColumn.setCellFactory(tc -> new TableCell<Book, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", price));
                }
            }
        });

        bookTable.setItems(bookData);
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        welcomeLabel.setText("Welcome, " + user.getUsername() + " (" + user.getRole() + ")");
        loadAllBooks();
    }

    @FXML
    private void handleViewAll() {
        loadAllBooks();
        searchField.clear();
        statusLabel.setText("Showing all books");
    }

    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();

        if (searchTerm.isEmpty()) {
            loadAllBooks();
            return;
        }

        try {
            List<Book> allBooks = FileHandler.loadBooks();
            ObservableList<Book> filteredBooks = FXCollections.observableArrayList();

            for (Book book : allBooks) {
                if (book.matchesSearch(searchTerm)) {
                    filteredBooks.add(book);
                }
            }

            bookData.setAll(filteredBooks);
            statusLabel.setText("Found " + filteredBooks.size() + " books matching '" + searchTerm + "'");

            if (filteredBooks.isEmpty()) {
                statusLabel.setText("No books found matching '" + searchTerm + "'");
            }

        } catch (Exception e) {
            showAlert("Error", "Failed to search books: " + e.getMessage());
        }
    }

    private void loadAllBooks() {
        try {
            List<Book> books = FileHandler.loadBooks();
            bookData.setAll(books);
            statusLabel.setText("Showing " + books.size() + " books");
        } catch (Exception e) {
            showAlert("Error", "Failed to load books: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        loadAllBooks();
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/city_bookshop/login.fxml")
            );
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) searchField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("City Bookshop Login");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}