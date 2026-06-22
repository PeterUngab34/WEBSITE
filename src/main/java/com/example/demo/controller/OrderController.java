package com.example.demo.controller;

import com.example.demo.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders")
    public String history(java.security.Principal principal, Model model) {
        model.addAttribute("orders", orderService.findAllOrders());
        boolean isAdmin = false;
        if (principal instanceof org.springframework.security.core.Authentication) {
            org.springframework.security.core.Authentication auth = (org.springframework.security.core.Authentication) principal;
            isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        }
        model.addAttribute("isAdmin", isAdmin);
        return "orders";
    }

    @GetMapping("/orders/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.findById(id));
        return "order-detail";
    }

    @PostMapping("/orders/reset")
    public String reset(RedirectAttributes redirectAttributes) {
        orderService.resetOrderHistory();
        redirectAttributes.addFlashAttribute("success", "Sales and order history have been reset.");
        return "redirect:/orders";
    }
}
