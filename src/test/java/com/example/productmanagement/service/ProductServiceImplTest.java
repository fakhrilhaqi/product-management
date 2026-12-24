package com.example.productmanagement.service;

import com.example.productmanagement.entity.Product;
import com.example.productmanagement.exception.ResourceNotFoundException;
import com.example.productmanagement.repository.ProductRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1);
        product.setName("Laptop ASUS");
        product.setDescription("Laptop development");
        product.setPrice(new BigDecimal("8500000"));
    }

    @Test
    void createProduct_success() {
        when(productRepository.save(any(Product.class)))
                .thenReturn(product);

        Product result = productService.createProduct(product);

        assertNotNull(result);
        assertEquals("Laptop ASUS", result.getName());
        assertNotNull(result.getCreatedAt());

        verify(productRepository).save(product);
    }

    @Test
    void getAllProducts_success() {
        when(productRepository.findAll())
                .thenReturn(List.of(product));

        List<Product> result = productService.getAllProducts();

        assertEquals(1, result.size());
        assertEquals("Laptop ASUS", result.get(0).getName());

        verify(productRepository).findAll();
    }

    @Test
    void getAllProducts_empty() {
        when(productRepository.findAll())
                .thenReturn(List.of());

        List<Product> result = productService.getAllProducts();

        assertTrue(result.isEmpty());
    }

    @Test
    void getProductById_success() {
        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Product result = productService.getProductById(1);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Laptop ASUS", result.getName());

        verify(productRepository).findById(1L);
    }

    @Test
    void getProductById_notFound() {
        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductById(99)
        );

        verify(productRepository).findById(99L);
    }

    @Test
    void updateProduct_success() {
        Product updated = new Product();
        updated.setName("Laptop Lenovo");
        updated.setDescription("Updated description");
        updated.setPrice(new BigDecimal("9000000"));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.updateProduct(1, updated);

        assertEquals("Laptop Lenovo", result.getName());
        assertEquals("Updated description", result.getDescription());
        assertEquals(
                0,
                new BigDecimal("9000000").compareTo(result.getPrice())
        );

        verify(productRepository).save(product);
    }

    @Test
    void updateProduct_notFound() {
        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.updateProduct(99, product)
        );

        verify(productRepository, never())
                .save(any(Product.class));
    }

    @Test
    void deleteProduct_success() {
        when(productRepository.existsById(1L))
                .thenReturn(true);

        productService.deleteProduct(1);

        verify(productRepository).existsById(1L);
        verify(productRepository).deleteById(1L);
    }

    @Test
    void deleteProduct_notFound() {
        when(productRepository.existsById(99L))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.deleteProduct(99)
        );

        verify(productRepository, never())
                .deleteById(anyLong());
    }

    @Test
    void searchProducts_success() {
        when(productRepository.findAll(
                any(Specification.class)
        )).thenReturn(List.of(product));

        List<Product> result = productService.searchProducts(
                "Laptop",
                new BigDecimal("5000000"),
                new BigDecimal("10000000")
        );

        assertEquals(1, result.size());
        assertEquals("Laptop ASUS", result.get(0).getName());

        verify(productRepository)
                .findAll(any(Specification.class));
    }

    @Test
    void searchProducts_invalidPriceRange() {
        BigDecimal minPrice = new BigDecimal("10000000");
        BigDecimal maxPrice = new BigDecimal("5000000");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> productService.searchProducts(
                        null,
                        minPrice,
                        maxPrice
                )
        );

        assertEquals(
                "Minimum price cannot be greater than maximum price",
                exception.getMessage()
        );

        verifyNoInteractions(productRepository);
    }

}
