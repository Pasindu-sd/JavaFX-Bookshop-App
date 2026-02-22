package com.example.city_bookshop.util;

import com.example.city_bookshop.model.Book;
import com.example.city_bookshop.model.User;
import com.example.city_bookshop.model.Cashier;
import com.example.city_bookshop.model.Manager;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {
    private static final String BOOK_FILE = "books.txt";
    private static final String USER_FILE = "users.txt";

    // ========== BOOK OPERATIONS ==========

    public static void saveBook(Book book) throws IOException {
        List<Book> books = loadBooks();

        // Check if book ID already exists
        for (Book b : books) {
            if (b.getId() == book.getId()) {
                throw new IOException("Book ID already exists!");
            }
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(BOOK_FILE, true))) {
            bw.write(book.toFileString());
            bw.newLine();
        }
    }

    public static List<Book> loadBooks() throws IOException {
        List<Book> books = new ArrayList<>();
        File file = new File(BOOK_FILE);

        if (!file.exists()) {
            createDefaultBooksFile();
            file = new File(BOOK_FILE);
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] data = line.split(",");
                if (data.length == 4) {
                    try {
                        Book book = new Book(
                                Integer.parseInt(data[0].trim()),
                                data[1].trim(),
                                data[2].trim(),
                                Double.parseDouble(data[3].trim())
                        );
                        books.add(book);
                    } catch (NumberFormatException e) {
                        System.err.println("Error parsing book: " + line);
                    }
                }
            }
        }
        return books;
    }

    public static void deleteBook(int bookId) throws IOException {
        List<Book> books = loadBooks();
        List<Book> updatedBooks = new ArrayList<>();

        for (Book book : books) {
            if (book.getId() != bookId) {
                updatedBooks.add(book);
            }
        }

        // Write all books back
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(BOOK_FILE))) {
            for (Book book : updatedBooks) {
                bw.write(book.toFileString());
                bw.newLine();
            }
        }
    }

    private static void createDefaultBooksFile() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(BOOK_FILE))) {
            bw.write("1,The Great Gatsby,Fiction,12.99");
            bw.newLine();
            bw.write("2,Java Programming,Technical,45.50");
            bw.newLine();
            bw.write("3,Clean Code,Technical,38.75");
            bw.newLine();
            bw.write("4,The Hobbit,Fantasy,15.99");
            bw.newLine();
        }
    }

    // ========== USER OPERATIONS ==========

    public static User authenticateUser(String username, String password) throws IOException {
        File file = new File(USER_FILE);

        if (!file.exists()) {
            createDefaultUsersFile();
            file = new File(USER_FILE);
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] data = line.split(",");
                if (data.length >= 3 && data[0].equals(username) && data[1].equals(password)) {
                    // Polymorphism - returning different user types
                    if (data[2].equals("Manager")) {
                        return new Manager(username, password);
                    } else {
                        return new Cashier(username, password);
                    }
                }
            }
        }
        return null;
    }

    public static void saveUser(String username, String password, String role) throws IOException {
        // Check if username already exists
        File file = new File(USER_FILE);
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] data = line.split(",");
                    if (data.length >= 1 && data[0].equals(username)) {
                        throw new IOException("Username already exists!");
                    }
                }
            }
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(USER_FILE, true))) {
            bw.write(username + "," + password + "," + role);
            bw.newLine();
        }
    }

    private static void createDefaultUsersFile() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(USER_FILE))) {
            bw.write("admin,123,Manager");
            bw.newLine();
            bw.write("cashier,123,Cashier");
            bw.newLine();
        }
    }
}