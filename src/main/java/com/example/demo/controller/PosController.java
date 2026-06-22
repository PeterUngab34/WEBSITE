package com.example.demo.controller;

import com.example.demo.service.CartLineRequest;
import com.example.demo.service.CakeService;
import com.example.demo.service.OrderService;
import com.example.demo.service.OutOfStockException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PosController {

    private final CakeService cakeService;
    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    public PosController(CakeService cakeService, OrderService orderService, ObjectMapper objectMapper) {
        this.cakeService = cakeService;
        this.orderService = orderService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/pos")
    public String pos(Model model) {
        model.addAttribute("cakes", cakeService.findAvailable());
        model.addAttribute("serviceChargeRate", OrderService.SERVICE_CHARGE_RATE);
        return "pos";
    }

    @PostMapping("/checkout")
    public String checkout(
            @RequestParam String cartJson,
            @RequestParam(defaultValue = "0") BigDecimal discountAmount,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            List<CartLineRequest> cartLines = objectMapper.readValue(cartJson, new TypeReference<>() {
            });
            Long orderId = orderService.checkout(
                    cartLines,
                    discountAmount,
                    principal == null ? null : principal.getName()
            ).getId();
            redirectAttributes.addFlashAttribute("success", "Order #" + orderId + " completed.");
            return "redirect:/orders/" + orderId;
        } catch (OutOfStockException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", "Unable to process checkout. Please review the cart.");
        }
        return "redirect:/pos";
    }
}
