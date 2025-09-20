package com.practice.demo.service;

import com.practice.demo.entity.ProductsEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;


public interface ProductService {

    Page<ProductsEntity> searchProducts(String keyword, Pageable pageable);

    List<ProductsEntity> allProducts();
}
