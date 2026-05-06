package com.trading.models;

public class Product {
    public int id;
    public String name;
    public double price;
    public int sellerId;

    public Product(int id, String name, double price, int sellerId) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.sellerId = sellerId;
    }
}