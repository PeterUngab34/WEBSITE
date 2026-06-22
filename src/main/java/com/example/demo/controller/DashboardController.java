package com.example.demo.controller;

import com.example.demo.service.CakeService;
import com.example.demo.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final CakeService cakeService;
    private final OrderService orderService;

    public DashboardController(CakeService cakeService, OrderService orderService) {
        this.cakeService = cakeService;
        this.orderService = orderService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("summary", orderService.dashboardSummary(cakeService.countLowStock()));
        model.addAttribute("recentOrders", orderService.findRecentOrders());
        model.addAttribute("cakes", cakeService.findAll());
        model.addAttribute("lowStockCakes", cakeService.findLowStock());
        model.addAttribute("chartLabels", orderService.labelsForLastSevenDays());
        model.addAttribute("chartValues", orderService.salesForLastSevenDays());
        return "dashboard";
    }
}
