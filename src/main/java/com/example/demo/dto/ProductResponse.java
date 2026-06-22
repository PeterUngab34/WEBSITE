package com.example.demo.dto;

import com.example.demo.model.Cake;
import java.math.BigDecimal;

public class ProductResponse {

    private Long id;
    private String name;
    private BigDecimal price;
    private int stock;

    public ProductResponse(Long id, String name, BigDecimal price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public static ProductResponse fromCake(Cake cake) {
        return new ProductResponse(
                cake.getId(),
                cake.getName(),
                cake.getPrice(),
                cake.getStockQuantity()
        );
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }
}
