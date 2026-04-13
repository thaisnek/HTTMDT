package com.example.webtmdt.dto.product;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
public class ProductListResponse {
    private Long id;
    private String name;
    private BigDecimal basePrice;
    private String brand;
    private String material;
    private String status;
    private String categoryName;
    private String thumbnailUrl;
}
