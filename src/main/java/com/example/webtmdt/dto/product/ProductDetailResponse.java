package com.example.webtmdt.dto.product;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
public class ProductDetailResponse {
    private Long id;
    private String name;
    private String description;
    private String brand;
    private String material;
    private BigDecimal basePrice;
    private String status;
    private Long categoryId;
    private String categoryName;
    
    private List<ProductImageDto> images;
    private List<ProductVariantDto> variants;
}
