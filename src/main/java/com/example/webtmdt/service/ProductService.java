package com.example.webtmdt.service;

import com.example.webtmdt.dto.product.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {
    Page<ProductListResponse> getAllProducts(Pageable pageable, Long categoryId, String brand, String search);
    ProductDetailResponse getProductById(Long id);
    ProductDetailResponse createProduct(CreateProductRequest request);
    ProductDetailResponse updateProduct(Long id, UpdateProductRequest request);
    void deleteProduct(Long id);
    void updateStock(Long variantId, int newQuantity);
}
