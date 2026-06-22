package com.example.demo.service;

import com.example.demo.model.Cake;
import com.example.demo.repository.CakeRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CakeService {

    private final CakeRepository cakeRepository;

    public CakeService(CakeRepository cakeRepository) {
        this.cakeRepository = cakeRepository;
    }

    public List<Cake> findAll() {
        return cakeRepository.findAll();
    }

    public List<Cake> findAvailable() {
        return cakeRepository.findByStockQuantityGreaterThanOrderByNameAsc(0);
    }

    public Cake findById(Long id) {
        return cakeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cake not found"));
    }

    public Cake save(Cake cake) {
        validateCake(cake);
        return cakeRepository.save(cake);
    }

    public void delete(Long id) {
        cakeRepository.deleteById(id);
    }

    public long countLowStock() {
        return cakeRepository.findAll().stream()
                .filter(cake -> cake.getStockQuantity() <= 3)
                .count();
    }

    public List<Cake> findLowStock() {
        return cakeRepository.findAll().stream()
                .filter(cake -> cake.getStockQuantity() <= 3)
                .toList();
    }

    private void validateCake(Cake cake) {
        if (cake.getPrice() == null || cake.getPrice().signum() < 0) {
            throw new IllegalArgumentException("Cake price must be zero or greater");
        }
        if (cake.getStockQuantity() < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }
    }
}
