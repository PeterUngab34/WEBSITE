package com.example.demo.controller;

import com.example.demo.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ReceiptController {

    private final OrderService orderService;

    public ReceiptController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/receipts/{id}")
    public String receipt(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.findById(id));
        return "receipt";
    }
}
