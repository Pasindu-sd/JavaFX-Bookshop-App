package com.example.city_bookshop.model;

public abstract class User {
    // Encapsulation - private fields
    private String username;
    private String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Encapsulation - public getters
    public String getUsername() {
        return username;
    }

    public boolean validatePassword(String password) {
        return this.password.equals(password);
    }

    // Abstract methods - Abstraction
    public abstract String getRole();
    public abstract boolean canAddBooks();
    public abstract boolean canCreateUsers();
}