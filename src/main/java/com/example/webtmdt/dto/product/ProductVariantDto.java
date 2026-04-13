package com.example.webtmdt.dto.product;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
public class ProductVariantDto {
    private Long id;
    private String color;
    private String size;
    private BigDecimal priceOverride;
    private Integer stockQuantity;
    private Boolean active;
}
