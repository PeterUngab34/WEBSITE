package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "cakes")
public class Cake {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int stockQuantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CakeCategory category;

    @Column(length = 200)
    private String flavorOptions;

    @Column(length = 200)
    private String sizeOptions;

    public Cake() {
    }

    public Cake(String name, String description, BigDecimal price, int stockQuantity,
                CakeCategory category, String flavorOptions, String sizeOptions) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.category = category;
        this.flavorOptions = flavorOptions;
        this.sizeOptions = sizeOptions;
    }

    public boolean hasStock(int quantity) {
        return stockQuantity >= quantity;
    }

    public void deductStock(int quantity) {
        if (!hasStock(quantity)) {
            throw new IllegalArgumentException("Not enough stock for " + name);
        }
        this.stockQuantity -= quantity;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public CakeCategory getCategory() {
        return category;
    }

    public void setCategory(CakeCategory category) {
        this.category = category;
    }

    public String getFlavorOptions() {
        return flavorOptions;
    }

    public void setFlavorOptions(String flavorOptions) {
        this.flavorOptions = flavorOptions;
    }

    public String getSizeOptions() {
        return sizeOptions;
    }

    public void setSizeOptions(String sizeOptions) {
        this.sizeOptions = sizeOptions;
    }
}
