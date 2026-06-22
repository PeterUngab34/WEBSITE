package com.example.demo.repository;

import com.example.demo.model.Cake;
import com.example.demo.model.CakeCategory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CakeRepository extends JpaRepository<Cake, Long> {

    List<Cake> findByCategoryOrderByNameAsc(CakeCategory category);

    List<Cake> findByStockQuantityGreaterThanOrderByNameAsc(int stockQuantity);
}
