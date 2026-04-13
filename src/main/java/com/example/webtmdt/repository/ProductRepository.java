package com.example.webtmdt.repository;

import com.example.webtmdt.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByStatus(String status, Pageable pageable);
    Page<Product> findByCategoryIdAndStatus(Long categoryId, String status, Pageable pageable);
    Page<Product> findByBrandAndStatus(String brand, String status, Pageable pageable);
    Page<Product> findByNameContainingIgnoreCaseAndStatus(String name, String status, Pageable pageable);
}
