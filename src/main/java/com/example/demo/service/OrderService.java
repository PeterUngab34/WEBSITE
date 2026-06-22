package com.example.demo.service;

import com.example.demo.dto.CartItemDTO;
import com.example.demo.model.Cake;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.OrderStatus;
import com.example.demo.repository.CakeRepository;
import com.example.demo.repository.OrderRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    public static final BigDecimal SERVICE_CHARGE_RATE = new BigDecimal("0.10");

    private final OrderRepository orderRepository;
    private final CakeRepository cakeRepository;

    public OrderService(OrderRepository orderRepository, CakeRepository cakeRepository) {
        this.orderRepository = orderRepository;
        this.cakeRepository = cakeRepository;
    }

    @Transactional
    public Order checkout(List<CartLineRequest> cartLines) {
        return checkout(cartLines, BigDecimal.ZERO, null);
    }

    @Transactional
    public Order checkout(List<CartLineRequest> cartLines, BigDecimal discountAmount, String cashierUsername) {
        if (cartLines == null || cartLines.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        Order order = new Order();
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.COMPLETED);

        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartLineRequest line : cartLines) {
            if (line.getQuantity() <= 0) {
                continue;
            }

            Cake cake = cakeRepository.findById(line.getCakeId())
                    .orElseThrow(() -> new IllegalArgumentException("Cake not found"));

            if (!cake.hasStock(line.getQuantity())) {
                throw new OutOfStockException(cake.getName() + " only has " + cake.getStockQuantity() + " item(s) left.");
            }

            cake.deductStock(line.getQuantity());
            OrderItem item = new OrderItem(
                    cake,
                    line.getQuantity(),
                    cake.getPrice(),
                    cleanOption(line.getSelectedFlavor()),
                    cleanOption(line.getSelectedSize())
            );
            order.addItem(item);
            subtotal = subtotal.add(item.getLineTotal());
        }

        if (order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cart must include at least one item");
        }

        BigDecimal safeDiscount = normalizeDiscount(discountAmount, subtotal);
        BigDecimal discountedSubtotal = subtotal.subtract(safeDiscount);
        BigDecimal serviceCharge = discountedSubtotal.multiply(SERVICE_CHARGE_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = discountedSubtotal.add(serviceCharge).setScale(2, RoundingMode.HALF_UP);

        order.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        order.setServiceCharge(serviceCharge);
        order.setDiscountAmount(safeDiscount);
        order.setTotal(total);
        order.setCashierUsername(cashierUsername);
        return orderRepository.save(order);
    }

    @Transactional
    public Order createOrder(List<CartItemDTO> cartItems) {
        return createOrder(cartItems, null);
    }

    @Transactional
    public Order createOrder(List<CartItemDTO> cartItems, String cashierUsername) {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        List<CartLineRequest> cartLines = cartItems.stream()
                .map(this::toCartLineRequest)
                .toList();

        return checkout(cartLines, BigDecimal.ZERO, cashierUsername);
    }

    public BigDecimal incomeForDate(LocalDate date) {
        return orderRepository.sumTotalByCreatedAtBetweenAndStatus(
                date.atStartOfDay(),
                date.plusDays(1).atStartOfDay(),
                OrderStatus.COMPLETED
        );
    }

    public List<Order> ordersForDate(LocalDate date) {
        return orderRepository.findAllByCreatedAtBetweenOrderByCreatedAtDesc(
                date.atStartOfDay(),
                date.plusDays(1).atStartOfDay()
        );
    }

    public List<BigDecimal> salesForLastSevenDays() {
        LocalDate start = LocalDate.now().minusDays(6);
        return java.util.stream.IntStream.range(0, 7)
                .mapToObj(start::plusDays)
                .map(this::incomeForDate)
                .toList();
    }

    public List<String> labelsForLastSevenDays() {
        LocalDate start = LocalDate.now().minusDays(6);
        return java.util.stream.IntStream.range(0, 7)
                .mapToObj(start::plusDays)
                .map(date -> date.getMonth().toString().substring(0, 3) + " " + date.getDayOfMonth())
                .toList();
    }

    public List<Order> findRecentOrders() {
        return orderRepository.findTop10ByOrderByCreatedAtDesc();
    }

    public List<Order> findAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    public Order findById(Long id) {
        return orderRepository.findWithItemsById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }

    public DashboardSummary dashboardSummary(long lowStockItems) {
        LocalDate today = LocalDate.now();
        BigDecimal dailySales = orderRepository.sumTotalByCreatedAtBetweenAndStatus(
                today.atStartOfDay(),
                today.plusDays(1).atStartOfDay(),
                OrderStatus.COMPLETED
        );
        return new DashboardSummary(
                dailySales,
                orderRepository.countByStatus(OrderStatus.COMPLETED),
                orderRepository.countByStatus(OrderStatus.PENDING),
                lowStockItems
        );
    }

    @Transactional
    public void resetOrderHistory() {
        orderRepository.deleteAll();
    }

    private String cleanOption(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private BigDecimal normalizeDiscount(BigDecimal discountAmount, BigDecimal subtotal) {
        if (discountAmount == null || discountAmount.signum() <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (discountAmount.compareTo(subtotal) > 0) {
            throw new IllegalArgumentException("Discount cannot exceed subtotal");
        }
        return discountAmount.setScale(2, RoundingMode.HALF_UP);
    }

    private CartLineRequest toCartLineRequest(CartItemDTO item) {
        CartLineRequest line = new CartLineRequest();
        line.setCakeId(item.getProductId());
        line.setQuantity(item.getQuantity());
        return line;
    }
}
