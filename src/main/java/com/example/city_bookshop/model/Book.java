package com.example.city_bookshop.model;

public class Book {
    // Encapsulation - private fields
    private int id;
    private String name;
    private String category;
    private double price;

    // Constructor - Object creation
    public Book(int id, String name, String category, double price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
    }

    // Encapsulation - getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }

    // Business logic methods
    public boolean matchesSearch(String searchTerm) {
        if (searchTerm == null || searchTerm.isEmpty()) return true;

        String searchLower = searchTerm.toLowerCase();

        return String.valueOf(id).equals(searchTerm) ||
                name.toLowerCase().contains(searchLower) ||
                category.toLowerCase().contains(searchLower) ||
                String.valueOf(price).contains(searchTerm);
    }

    // File format method
    public String toFileString() {
        return id + "," + name + "," + category + "," + price;
    }

    @Override // Polymorphism - toString override
    public String toString() {
        return String.format("ID: %d | %s | %s | $%.2f", id, name, category, price);
    }
}