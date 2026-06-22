package com.example.demo.controller;

import com.example.demo.model.Cake;
import com.example.demo.model.CakeCategory;
import com.example.demo.service.CakeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CakeController {

    private final CakeService cakeService;

    public CakeController(CakeService cakeService) {
        this.cakeService = cakeService;
    }

    @GetMapping("/cakes")
    public String list(Model model) {
        model.addAttribute("cakes", cakeService.findAll());
        model.addAttribute("cake", new Cake());
        model.addAttribute("categories", CakeCategory.values());
        return "cakes";
    }

    @GetMapping("/cakes/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("cakes", cakeService.findAll());
        model.addAttribute("cake", cakeService.findById(id));
        model.addAttribute("categories", CakeCategory.values());
        return "cakes";
    }

    @PostMapping("/cakes")
    public String save(@ModelAttribute Cake cake, RedirectAttributes redirectAttributes) {
        try {
            cakeService.save(cake);
            redirectAttributes.addFlashAttribute("success", "Cake saved successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cakes";
    }

    @PostMapping("/cakes/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        cakeService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Cake deleted successfully.");
        return "redirect:/cakes";
    }
}
