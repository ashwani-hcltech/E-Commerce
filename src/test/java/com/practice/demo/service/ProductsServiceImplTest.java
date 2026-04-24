package com.practice.demo.service;

import com.practice.demo.entity.ProductsEntity;
import com.practice.demo.repository.ProductsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductsServiceImplTest {

    @Mock
    private ProductsRepository productsRepository;

    @InjectMocks
    private ProductsServiceImpl productsService;

    private List<ProductsEntity> productList;

    @BeforeEach
    public void setUp() {
        productList = new ArrayList<>();

        ProductsEntity product1 = new ProductsEntity();
        product1.setId(1L);
        product1.setName("Product 1");
        product1.setPrice(100.0);
        product1.setDescription("Description 1");

        ProductsEntity product2 = new ProductsEntity();
        product2.setId(2L);
        product2.setName("Product 2");
        product2.setPrice(200.0);
        product2.setDescription("Description 2");

        productList.add(product1);
        productList.add(product2);
    }

    @Test
    public void testAllProductsSuccess() {
        when(productsRepository.findAll()).thenReturn(productList);

        List<ProductsEntity> result = productsService.allProducts();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(productsRepository, times(1)).findAll();
    }

    @Test
    public void testAllProductsEmpty() {
        when(productsRepository.findAll()).thenReturn(new ArrayList<>());

        List<ProductsEntity> result = productsService.allProducts();

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    public void testSearchProductsSuccess() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<ProductsEntity> page = new PageImpl<>(productList, pageable, 2);

        when(productsRepository.searchProducts("Product", pageable)).thenReturn(page);

        Page<ProductsEntity> result = productsService.searchProducts("Product", pageable);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        verify(productsRepository, times(1)).searchProducts("Product", pageable);
    }

    @Test
    public void testSearchProductsEmpty() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<ProductsEntity> emptyPage = new PageImpl<>(new ArrayList<>(), pageable, 0);

        when(productsRepository.searchProducts("NonExistent", pageable)).thenReturn(emptyPage);

        Page<ProductsEntity> result = productsService.searchProducts("NonExistent", pageable);

        assertNotNull(result);
        assertEquals(0, result.getContent().size());
    }

    @Test
    public void testSearchProductsWithKeyword() {
        Pageable pageable = PageRequest.of(0, 5);
        ProductsEntity product = productList.get(0);
        Page<ProductsEntity> page = new PageImpl<>(List.of(product), pageable, 1);

        when(productsRepository.searchProducts("Product 1", pageable)).thenReturn(page);

        Page<ProductsEntity> result = productsService.searchProducts("Product 1", pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Product 1", result.getContent().get(0).getName());
    }

    @Test
    public void testSearchProductsPagination() {
        Pageable pageable = PageRequest.of(1, 1);
        ProductsEntity product = productList.get(1);
        Page<ProductsEntity> page = new PageImpl<>(List.of(product), pageable, 2);

        when(productsRepository.searchProducts("Product", pageable)).thenReturn(page);

        Page<ProductsEntity> result = productsService.searchProducts("Product", pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertTrue(result.hasNext() || result.hasPrevious() || result.getNumber() >= 1);
    }
}

