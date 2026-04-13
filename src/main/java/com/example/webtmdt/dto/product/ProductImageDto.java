package com.example.webtmdt.dto.product;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ProductImageDto {
    private Long id;
    private String imageUrl;
    private Boolean isPrimary;
}
