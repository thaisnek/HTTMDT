package com.example.webtmdt.controller;

import com.example.webtmdt.dto.product.CreateProductRequest;
import com.example.webtmdt.dto.product.ProductDetailResponse;
import com.example.webtmdt.dto.product.UpdateProductRequest;
import com.example.webtmdt.dto.response.ApiResponse;
import com.example.webtmdt.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> createProduct(@Valid @RequestBody CreateProductRequest request) {
        ProductDetailResponse response = productService.createProduct(request);
        return ResponseEntity.ok(ApiResponse.success("Thêm mới đồ chơi/sản phẩm thành công!", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> updateProduct(@PathVariable Long id, @RequestBody UpdateProductRequest request) {
        ProductDetailResponse response = productService.updateProduct(id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thông tin thành công!", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Đã chuyển trạng thái đồ chơi thành Ngừng Kinh Doanh", null));
    }

    @PatchMapping("/{variantId}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> updateStock(@PathVariable Long variantId, @RequestParam int newQuantity) {
        productService.updateStock(variantId, newQuantity);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật mã hàng hóa tồn kho thành công", null));
    }
}
