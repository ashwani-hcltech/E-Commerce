package com.practice.demo.service;

import com.practice.demo.entity.ProductsEntity;
import com.practice.demo.repository.ProductsRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class ProductsServiceImpl implements ProductService{

    private final ProductsRepository productsRepository;

    public ProductsServiceImpl(ProductsRepository productsRepository) {
        this.productsRepository = productsRepository;
    }

    @Override
    public Page<ProductsEntity> searchProducts(String keyword, Pageable pageable) {
        return productsRepository.searchProducts(keyword, pageable);
    }

    @Override
    @Cacheable(value = "products", key = "'all'")
    public List<ProductsEntity> allProducts() {
        return productsRepository.findAll();
    }
}
