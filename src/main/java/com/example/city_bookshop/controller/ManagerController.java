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
import java.util.Optional;

public class ManagerController {

    @FXML private TableView<Book> bookTable;
    @FXML private TableColumn<Book, Integer> idColumn;
    @FXML private TableColumn<Book, String> nameColumn;
    @FXML private TableColumn<Book, String> categoryColumn;
    @FXML private TableColumn<Book, Double> priceColumn;

    @FXML private TextField searchField;
    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private TextField categoryField;
    @FXML private TextField priceField;

    @FXML private TextField newUserField;
    @FXML private PasswordField newPassField;
    @FXML private ComboBox<String> roleBox;

    @FXML private Label welcomeLabel;
    @FXML private Label statusLabel;
    @FXML private TabPane tabPane;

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
        roleBox.getItems().addAll("Cashier", "Manager");

        // Add selection listener to populate fields when book is selected
        bookTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        idField.setText(String.valueOf(newSelection.getId()));
                        nameField.setText(newSelection.getName());
                        categoryField.setText(newSelection.getCategory());
                        priceField.setText(String.valueOf(newSelection.getPrice()));
                    }
                }
        );
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        welcomeLabel.setText("Welcome, " + user.getUsername() + " (" + user.getRole() + ")");
        loadAllBooks();
    }

    // ========== BOOK OPERATIONS ==========

    @FXML
    private void handleAddBook() {
        try {
            // Validate inputs
            if (idField.getText().isEmpty() || nameField.getText().isEmpty() ||
                    categoryField.getText().isEmpty() || priceField.getText().isEmpty()) {
                showAlert("Error", "All fields are required!");
                return;
            }

            int id = Integer.parseInt(idField.getText().trim());
            String name = nameField.getText().trim();
            String category = categoryField.getText().trim();
            double price = Double.parseDouble(priceField.getText().trim());

            Book book = new Book(id, name, category, price);
            FileHandler.saveBook(book);

            showAlert("Success", "Book added successfully!");
            clearBookFields();
            loadAllBooks();
            statusLabel.setText("Book added: " + name);

        } catch (NumberFormatException e) {
            showAlert("Error", "ID must be a number and Price must be a valid decimal!");
        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    @FXML
    private void handleDeleteBook() {
        Book selectedBook = bookTable.getSelectionModel().getSelectedItem();

        if (selectedBook == null) {
            showAlert("No Selection", "Please select a book to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Book");
        confirm.setContentText("Are you sure you want to delete:\n" + selectedBook);

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                FileHandler.deleteBook(selectedBook.getId());
                loadAllBooks();
                clearBookFields();
                statusLabel.setText("Book deleted: " + selectedBook.getName());
                showAlert("Success", "Book deleted successfully!");
            } catch (Exception e) {
                showAlert("Error", "Failed to delete book: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleSearchBooks() {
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

        } catch (Exception e) {
            showAlert("Error", "Failed to search books: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        loadAllBooks();
        searchField.clear();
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

    private void clearBookFields() {
        idField.clear();
        nameField.clear();
        categoryField.clear();
        priceField.clear();
    }

    // ========== USER OPERATIONS ==========

    @FXML
    private void handleCreateUser() {
        try {
            String username = newUserField.getText().trim();
            String password = newPassField.getText().trim();
            String role = roleBox.getValue();

            if (username.isEmpty() || password.isEmpty() || role == null) {
                showAlert("Error", "All fields are required!");
                return;
            }

            FileHandler.saveUser(username, password, role);

            showAlert("Success", "User created successfully!");
            newUserField.clear();
            newPassField.clear();
            roleBox.setValue(null);
            statusLabel.setText("User created: " + username);

        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    // ========== COMMON OPERATIONS ==========

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/city_bookshop/login.fxml")
            );
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("City Bookshop Login");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}