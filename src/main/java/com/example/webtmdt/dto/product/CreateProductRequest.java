package com.example.webtmdt.dto.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class CreateProductRequest {
    
    @NotBlank(message = "Tên đồ chơi không được để trống")
    private String name;

    private String description;
    private String brand;
    private String material;

    @NotNull(message = "Giá cơ bản không được để trống")
    private BigDecimal basePrice;

    private String status;

    @NotNull(message = "Danh mục không được để trống")
    private Long categoryId;

    private Long supplierId;

    // Danh sách biến thể (Phân loại tuổi, loại màu sắc kho)
    private List<ProductVariantDto> variants;

    // Danh sách ảnh 
    private List<ProductImageDto> images;
}
