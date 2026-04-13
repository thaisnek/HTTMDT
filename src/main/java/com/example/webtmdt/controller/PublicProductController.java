package com.example.webtmdt.controller;

import com.example.webtmdt.dto.product.ProductDetailResponse;
import com.example.webtmdt.dto.product.ProductListResponse;
import com.example.webtmdt.dto.response.ApiResponse;
import com.example.webtmdt.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/products")
@RequiredArgsConstructor
public class PublicProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductListResponse>>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String search) {
            
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductListResponse> products = productService.getAllProducts(pageable, categoryId, brand, search);
        
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách đồ chơi thành công", products));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> getProductDetail(@PathVariable Long id) {
        ProductDetailResponse response = productService.getProductById(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết đồ chơi thành công", response));
    }
}
