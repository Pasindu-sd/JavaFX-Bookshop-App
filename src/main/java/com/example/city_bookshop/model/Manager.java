package com.example.city_bookshop.model;

public class Manager extends User {

    public Manager(String username, String password) {
        super(username, password); // Inheritance
    }

    @Override // Polymorphism
    public String getRole() {
        return "Manager";
    }

    @Override
    public boolean canAddBooks() {
        return true; // Manager can add books
    }

    @Override
    public boolean canCreateUsers() {
        return true; // Manager can create users
    }
}