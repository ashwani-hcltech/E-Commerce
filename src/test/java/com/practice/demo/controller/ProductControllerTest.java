package com.practice.demo.controller;

import com.practice.demo.entity.ProductsEntity;
import com.practice.demo.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private List<ProductsEntity> productList;

    @BeforeEach
    public void setUp() {
        productList = new ArrayList<>();
        ProductsEntity product1 = new ProductsEntity();
        product1.setId(1L);
        product1.setName("Product 1");
        product1.setPrice(100.0);

        ProductsEntity product2 = new ProductsEntity();
        product2.setId(2L);
        product2.setName("Product 2");
        product2.setPrice(200.0);

        productList.add(product1);
        productList.add(product2);
    }

    @Test
    public void testGetAllProductsSuccess() {
        when(productService.allProducts()).thenReturn(productList);

        ResponseEntity<?> response = productController.getAllProducts();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(productService, times(1)).allProducts();
    }

    @Test
    public void testGetAllProductsEmpty() {
        when(productService.allProducts()).thenReturn(new ArrayList<>());

        ResponseEntity<?> response = productController.getAllProducts();

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetAllProductsException() {
        when(productService.allProducts()).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<?> response = productController.getAllProducts();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testSearchProductsSuccess() {
        Page<ProductsEntity> page = new PageImpl<>(productList, PageRequest.of(0, 10), 2);
        when(productService.searchProducts(eq("Product"), any()))
                .thenReturn(page);

        ResponseEntity<?> response = productController.searchProducts("Product", 0, 10, "id", "asc");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(productService, times(1)).searchProducts(eq("Product"), any());
    }

    @Test
    public void testSearchProductsEmptyResult() {
        Page<ProductsEntity> emptyPage = new PageImpl<>(new ArrayList<>(), PageRequest.of(0, 10), 0);
        when(productService.searchProducts(eq("NonExistent"), any()))
                .thenReturn(emptyPage);

        ResponseEntity<?> response = productController.searchProducts("NonExistent", 0, 10, "id", "asc");

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testSearchProductsDescending() {
        Page<ProductsEntity> page = new PageImpl<>(productList, PageRequest.of(0, 10), 2);
        when(productService.searchProducts(eq("Product"), any()))
                .thenReturn(page);

        ResponseEntity<?> response = productController.searchProducts("Product", 0, 10, "price", "desc");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(productService, times(1)).searchProducts(eq("Product"), any());
    }

    @Test
    public void testSearchProductsPagination() {
        Page<ProductsEntity> page = new PageImpl<>(productList, PageRequest.of(1, 5), 10);
        when(productService.searchProducts(eq("Product"), any()))
                .thenReturn(page);

        ResponseEntity<?> response = productController.searchProducts("Product", 1, 5, "id", "asc");

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
}

