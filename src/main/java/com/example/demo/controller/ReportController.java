package com.example.demo.controller;

import com.example.demo.service.OrderService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ReportController {

    private final OrderService orderService;

    public ReportController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/reports/daily")
    public String daily(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Model model
    ) {
        LocalDate reportDate = date == null ? LocalDate.now() : date;
        model.addAttribute("reportDate", reportDate);
        model.addAttribute("income", orderService.incomeForDate(reportDate));
        model.addAttribute("orders", orderService.ordersForDate(reportDate));
        return "daily-report";
    }
}
