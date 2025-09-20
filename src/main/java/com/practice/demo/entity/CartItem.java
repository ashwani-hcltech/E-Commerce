package com.practice.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "cart_item")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public void setId(Long id) {
        this.id = id;
    }

    // Many-to-One mapping to Cart
    @ManyToOne
    @JoinColumn(name = "cart_id")
    private Cart cart;

    // Many-to-One mapping to ProductsEntity
    @ManyToOne
    @JoinColumn(name = "product_id")
    private ProductsEntity product;

    private int quantity;

    // Getters and Setters
    public Long getId() { return id; }

    public Cart getCart() { return cart; }
    public void setCart(Cart cart) { this.cart = cart; }

    public ProductsEntity getProduct() { return product; }
    public void setProduct(ProductsEntity product) { this.product = product; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}

