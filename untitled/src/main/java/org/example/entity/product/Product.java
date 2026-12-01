package org.example.entity.product;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false)
    private int priceWon;

    @Column(nullable = false)
    private int stock;

    protected Product() {
    }

    public Product(String name, int priceWon, int stock) {
        this.name = name;
        this.priceWon = priceWon;
        this.stock = stock;
    }

    public long id() {
        return id;
    }

    public String name() {
        return name;
    }

    public int priceWon() {
        return priceWon;
    }

    public int stock() {
        return stock;
    }

    public void decreaseStock(int quantity) {
        stock -= quantity;
    }
}
