package com.example.webtmdt.dto.product;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class UpdateProductRequest {
    private String name;
    private String description;
    private String brand;
    private String material;
    private BigDecimal basePrice;
    private String status;
    private Long categoryId;
    private Long supplierId;
}
