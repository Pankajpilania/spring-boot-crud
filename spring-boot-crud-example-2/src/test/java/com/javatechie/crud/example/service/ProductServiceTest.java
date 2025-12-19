package com.javatechie.crud.example.service;

import com.javatechie.crud.example.entity.Product;
import com.javatechie.crud.example.exception.ResourceNotFoundException;
import com.javatechie.crud.example.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1);
        product.setName("Laptop");
        product.setQuantity(10);
        product.setPrice(999.99);
    }

    @Test
    void saveProduct_ShouldReturnSavedProduct() {
        when(repository.save(any(Product.class))).thenReturn(product);

        Product savedProduct = service.saveProduct(product);

        assertNotNull(savedProduct);
        assertEquals("Laptop", savedProduct.getName());
        verify(repository, times(1)).save(product);
    }

    @Test
    void getProducts_ShouldReturnAllProducts() {
        List<Product> products = Arrays.asList(product);
        when(repository.findAll()).thenReturn(products);

        List<Product> result = service.getProducts();

        assertEquals(1, result.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    void getProductById_WithValidId_ShouldReturnProduct() {
        when(repository.findById(1)).thenReturn(Optional.of(product));

        Product result = service.getProductById(1);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Laptop", result.getName());
    }

    @Test
    void getProductById_WithInvalidId_ShouldThrowException() {
        when(repository.findById(anyInt())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            service.getProductById(999);
        });
    }

    @Test
    void updateProduct_WithValidId_ShouldReturnUpdatedProduct() {
        Product updatedDetails = new Product();
        updatedDetails.setName("Updated Laptop");
        updatedDetails.setQuantity(15);
        updatedDetails.setPrice(1099.99);

        when(repository.findById(1)).thenReturn(Optional.of(product));
        when(repository.save(any(Product.class))).thenReturn(product);

        Product result = service.updateProduct(1, updatedDetails);

        assertNotNull(result);
        verify(repository, times(1)).save(product);
    }

    @Test
    void deleteProduct_WithValidId_ShouldDeleteProduct() {
        when(repository.findById(1)).thenReturn(Optional.of(product));
        doNothing().when(repository).delete(product);

        assertDoesNotThrow(() -> service.deleteProduct(1));
        verify(repository, times(1)).delete(product);
    }

    @Test
    void deleteProduct_WithInvalidId_ShouldThrowException() {
        when(repository.findById(anyInt())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            service.deleteProduct(999);
        });
    }
}