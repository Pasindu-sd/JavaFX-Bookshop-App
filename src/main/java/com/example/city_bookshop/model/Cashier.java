package com.example.city_bookshop.model;

public class Cashier extends User {

    public Cashier(String username, String password) {
        super(username, password); // Inheritance
    }

    @Override // Polymorphism
    public String getRole() {
        return "Cashier";
    }

    @Override
    public boolean canAddBooks() {
        return false; // Cashier cannot add books
    }

    @Override
    public boolean canCreateUsers() {
        return false; // Cashier cannot create users
    }
}