package com.practice.demo.controller;

import com.practice.demo.utility.ApiResponse;
import com.practice.demo.entity.ProductsEntity;
import com.practice.demo.service.ProductService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("products/api/v1")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {

    private final ProductService productsService;

    @Autowired
    public ProductController(ProductService productsService) {
        this.productsService = productsService;
    }

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<ProductsEntity>> getAllProducts() {

        try {
            List<ProductsEntity> products = productsService.allProducts();

            ApiResponse response = new ApiResponse<>("Fetched all products", true, products);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ApiResponse<ProductsEntity> apiResponse = new ApiResponse<>("Products not fetched", false, null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiResponse);
        }
    }


    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<ProductsEntity>>> searchProducts(
            @RequestParam("keyword") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<ProductsEntity> productsPage = productsService.searchProducts(keyword, pageable);

        return ResponseEntity.ok(new ApiResponse<>("Products fetched successfully", true, productsPage));
    }
}