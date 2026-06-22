package com.example.demo.controller;

import com.example.demo.dto.CartItemDTO;
import com.example.demo.dto.OrderResponse;
import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.model.Cake;
import com.example.demo.model.CakeCategory;
import com.example.demo.service.CakeService;
import com.example.demo.service.OrderService;
import java.util.List;
import java.security.Principal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ApiController {

    private final CakeService cakeService;
    private final OrderService orderService;

    public ApiController(CakeService cakeService, OrderService orderService) {
        this.cakeService = cakeService;
        this.orderService = orderService;
    }

    @GetMapping("/products")
    public List<ProductResponse> getProducts() {
        return cakeService.findAll().stream()
                .map(ProductResponse::fromCake)
                .toList();
    }

    @PostMapping("/products")
    public ProductResponse addProduct(@RequestBody ProductRequest request) {
        Cake cake = new Cake();
        cake.setName(request.getName());
        cake.setPrice(request.getPrice());
        cake.setStockQuantity(request.getStock());
        cake.setCategory(CakeCategory.CUSTOM);

        return ProductResponse.fromCake(cakeService.save(cake));
    }

    @PostMapping("/orders")
    public OrderResponse checkout(@RequestBody List<CartItemDTO> cart, Principal principal) {
        return OrderResponse.fromOrder(orderService.createOrder(cart, principal == null ? null : principal.getName()));
    }
}
