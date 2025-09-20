package com.practice.demo.repository;

import com.practice.demo.entity.Cart;
import com.practice.demo.entity.CartItem;
import com.practice.demo.entity.ProductsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByCartAndProduct(Cart cart, ProductsEntity product);
    List<CartItem> findByCart(Cart cart);

}
