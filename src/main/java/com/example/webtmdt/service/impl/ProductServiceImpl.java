package com.example.webtmdt.service.impl;

import com.example.webtmdt.dto.product.*;
import com.example.webtmdt.entity.*;
import com.example.webtmdt.repository.*;
import com.example.webtmdt.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductImageRepository productImageRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    @Override
    public Page<ProductListResponse> getAllProducts(Pageable pageable, Long categoryId, String brand, String search) {
        Page<Product> products;
        
        if (search != null && !search.isEmpty()) {
            products = productRepository.findByNameContainingIgnoreCaseAndStatus(search, "ACTIVE", pageable);
        } else if (brand != null && !brand.isEmpty()) {
            products = productRepository.findByBrandAndStatus(brand, "ACTIVE", pageable);
        } else if (categoryId != null) {
            products = productRepository.findByCategoryIdAndStatus(categoryId, "ACTIVE", pageable);
        } else {
            products = productRepository.findByStatus("ACTIVE", pageable);
        }

        return products.map(product -> {
            String thumb = product.getImages() != null && !product.getImages().isEmpty() 
                    ? product.getImages().get(0).getImageUrl() : null;
            String catName = product.getCategory() != null ? product.getCategory().getName() : null;
            
            return ProductListResponse.builder()
                    .id(product.getId())
                    .name(product.getName())
                    .basePrice(product.getBasePrice())
                    .brand(product.getBrand())
                    .material(product.getMaterial())
                    .status(product.getStatus())
                    .categoryName(catName)
                    .thumbnailUrl(thumb)
                    .build();
        });
    }

    @Override
    public ProductDetailResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đồ chơi"));

        return mapToDetailResponse(product);
    }

    @Override
    @Transactional
    public ProductDetailResponse createProduct(CreateProductRequest request) {
        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Danh mục không hợp lệ"));
        }

        Supplier supplier = null;
        if (request.getSupplierId() != null) {
            supplier = supplierRepository.findById(request.getSupplierId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nhà cung cấp không hợp lệ"));
        }

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .brand(request.getBrand())
                .material(request.getMaterial())
                .basePrice(request.getBasePrice())
                .status(request.getStatus() != null ? request.getStatus() : "ACTIVE")
                .category(category)
                .supplier(supplier)
                .variants(new ArrayList<>())
                .images(new ArrayList<>())
                .build();

        // Map Variants
        if (request.getVariants() != null) {
            for (ProductVariantDto vDto : request.getVariants()) {
                ProductVariant variant = ProductVariant.builder()
                        .product(product)
                        .color(vDto.getColor())
                        .size(vDto.getSize())
                        .priceOverride(vDto.getPriceOverride())
                        .stockQuantity(vDto.getStockQuantity() != null ? vDto.getStockQuantity() : 0)
                        .active(vDto.getActive() != null ? vDto.getActive() : true)
                        .build();
                product.getVariants().add(variant);
            }
        }

        // Map Images
        if (request.getImages() != null) {
            for (ProductImageDto iDto : request.getImages()) {
                ProductImage image = ProductImage.builder()
                        .product(product)
                        .imageUrl(iDto.getImageUrl())
                        .thumbnail(iDto.getIsPrimary() != null ? iDto.getIsPrimary() : false)
                        .build();
                product.getImages().add(image);
            }
        }

        Product savedProduct = productRepository.save(product);
        return mapToDetailResponse(savedProduct);
    }

    @Override
    @Transactional
    public ProductDetailResponse updateProduct(Long id, UpdateProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đồ chơi"));

        if (request.getName() != null) product.setName(request.getName());
        if (request.getDescription() != null) product.setDescription(request.getDescription());
        if (request.getBrand() != null) product.setBrand(request.getBrand());
        if (request.getMaterial() != null) product.setMaterial(request.getMaterial());
        if (request.getBasePrice() != null) product.setBasePrice(request.getBasePrice());
        if (request.getStatus() != null) product.setStatus(request.getStatus());

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Danh mục không tồn tại"));
            product.setCategory(category);
        }

        Product updatedProduct = productRepository.save(product);
        return mapToDetailResponse(updatedProduct);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đồ chơi"));
        
        // Soft delete
        product.setStatus("INACTIVE");
        productRepository.save(product);
    }

    @Override
    @Transactional
    public void updateStock(Long variantId, int newQuantity) {
        ProductVariant variant = productVariantRepository.findById(variantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy phân loại/kiểu mẫu này"));
        
        variant.setStockQuantity(newQuantity);
        productVariantRepository.save(variant);
    }

    // Helper map responses
    private ProductDetailResponse mapToDetailResponse(Product product) {
        List<ProductImageDto> imgDtos = product.getImages() != null ? product.getImages().stream().map(img -> 
                ProductImageDto.builder()
                        .id(img.getId())
                        .imageUrl(img.getImageUrl())
                        .isPrimary(img.getThumbnail())
                        .build()
        ).collect(Collectors.toList()) : new ArrayList<>();

        List<ProductVariantDto> varDtos = product.getVariants() != null ? product.getVariants().stream().map(v -> 
                ProductVariantDto.builder()
                        .id(v.getId())
                        .color(v.getColor())
                        .size(v.getSize())
                        .priceOverride(v.getPriceOverride())
                        .stockQuantity(v.getStockQuantity())
                        .active(v.getActive())
                        .build()
        ).collect(Collectors.toList()) : new ArrayList<>();

        return ProductDetailResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .brand(product.getBrand())
                .material(product.getMaterial())
                .basePrice(product.getBasePrice())
                .status(product.getStatus())
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .images(imgDtos)
                .variants(varDtos)
                .build();
    }
}
