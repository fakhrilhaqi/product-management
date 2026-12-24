package com.example.productmanagement.controller;

import com.example.productmanagement.dto.request.Request;
import com.example.productmanagement.dto.response.ProductResponse;
import com.example.productmanagement.dto.response.Response;
import com.example.productmanagement.entity.Product;
import com.example.productmanagement.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("api/product")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;
    
    @PostMapping
    public ResponseEntity<Response<ProductResponse>> createProduct(
            @Valid @RequestBody Request request
    ) {
        Product product = toEntity(request);

        Product newProduct = productService.createProduct(product);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(success("Product created successfully", toResponse(newProduct)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Response<ProductResponse>> getProductById(
            @PathVariable int id
    ) {
        Product product = productService.getProductById(id);

        return ResponseEntity.ok(
                success(
                        "Product retrieved successfully",
                        toResponse(product)
                )
        );
    }

    @GetMapping
    public ResponseEntity<Response<List<ProductResponse>>> getProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice
    ) {
        List<Product> products;

        if (name != null || minPrice != null || maxPrice != null) {
            products = productService.searchProducts(
                    name, minPrice, maxPrice
            );
        } else {
            products = productService.getAllProducts();
        }

        List<ProductResponse> data = products.stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(
                success("Products retrieved successfully", data)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<Response<ProductResponse>> updateProduct(
            @PathVariable int id,
            @Valid @RequestBody Request request
    ) {
        Product product = toEntity(request);

        Product updated = productService.updateProduct(id, product);

        return ResponseEntity.ok(
                success(
                        "Product updated successfully",
                        toResponse(updated)
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable int id
    ) {
        productService.deleteProduct(id);

        return ResponseEntity.noContent().build();
    }

    private Product toEntity(Request request) {
        Product product = new Product();

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());

        return product;
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCreatedAt()
        );
    }

    private <T> Response<T> success(String message, T data) {
        return Response.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(Instant.now())
                .build();
    }
}
