package com.example.cart.controller;

import com.example.cart.dto.*;
import com.example.cart.entity.*;
import com.example.cart.service.ShoppingCartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ShoppingCartController {

    private final ShoppingCartService service;

    public ShoppingCartController(ShoppingCartService service) {
        this.service = service;
    }

    // 1. Add product
    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Product addProduct(@Valid @RequestBody ProductRequest request) {
        return service.addProduct(request);
    }

    @GetMapping("/products")
    public List<Product> getProducts() {
        return service.getProducts();
    }

    // 2. Update product
    @PutMapping("/products/{id}")
    public Product updateProduct(@PathVariable("id") Long id, @Valid @RequestBody ProductRequest request) {
        return service.updateProduct(id, request);
    }

    // 3. Add to cart
    @PostMapping("/cart/items")
    @ResponseStatus(HttpStatus.CREATED)
    public CartItem addToCart(@Valid @RequestBody AddToCartRequest request) {
        return service.addToCart(request);
    }

    @GetMapping("/cart/{cartId}")
    public List<CartItem> getCart(@PathVariable String cartId) {
        return service.getCart(cartId);
    }

    // 4. Final checkout
    @PostMapping("/cart/{cartId}/checkout")
    public CheckoutResponse checkout(@PathVariable String cartId) {
        return service.checkout(cartId);
    }

    @GetMapping("/products/{id}")
    public Product getProduct(@PathVariable("id") Long id) {
        return service.getProduct(id);
    }

    @DeleteMapping("/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable("id") Long id) {
        service.deleteProduct(id);
    }

    @DeleteMapping("/cart/{cartId}/items/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeCartItem(@PathVariable("cartId") String cartId,
                               @PathVariable("productId") Long productId) {
        service.removeCartItem(cartId, productId);
    }
}