package com.example.demo.dto;

import com.example.demo.model.OrderItem;
import java.math.BigDecimal;

public class OrderItemResponse {

    private Long productId;
    private String productName;
    private int quantity;
    private BigDecimal subtotal;

    public OrderItemResponse(Long productId, String productName, int quantity, BigDecimal subtotal) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.subtotal = subtotal;
    }

    public static OrderItemResponse fromOrderItem(OrderItem item) {
        return new OrderItemResponse(
                item.getCake().getId(),
                item.getCake().getName(),
                item.getQuantity(),
                item.getLineTotal()
        );
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}
