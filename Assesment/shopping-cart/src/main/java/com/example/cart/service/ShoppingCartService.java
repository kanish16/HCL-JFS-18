package com.example.cart.service;

import com.example.cart.dto.*;
import com.example.cart.entity.*;
import com.example.cart.exception.BusinessRuleException;
import com.example.cart.exception.ResourceNotFoundException;
import com.example.cart.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ShoppingCartService {

    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;

    public ShoppingCartService(ProductRepository productRepository,
                               CartItemRepository cartItemRepository,
                               OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.cartItemRepository = cartItemRepository;
        this.orderRepository = orderRepository;
    }

    // 1. Add product
    public Product addProduct(ProductRequest req) {
        Product product = new Product();
        product.setName(req.name());
        product.setPrice(req.price());
        product.setStock(req.stock());
        return productRepository.save(product);
    }

    public List<Product> getProducts() {
        return productRepository.findAll();
    }

    // 2. Update product
    public Product updateProduct(Long id, ProductRequest req) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        product.setName(req.name());
        product.setPrice(req.price());
        product.setStock(req.stock());
        return productRepository.save(product);
    }

    // 3. Add to cart
    @Transactional
    public CartItem addToCart(AddToCartRequest req) {
        Product product = productRepository.findById(req.productId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + req.productId()));

        CartItem item = cartItemRepository.findByCartIdAndProductId(req.cartId(), req.productId())
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setCartId(req.cartId());
                    newItem.setProduct(product);
                    newItem.setQuantity(0);
                    return newItem;
                });

        int updatedQty = item.getQuantity() + req.quantity();
        if (product.getStock() < updatedQty) {
            throw new IllegalStateException("Insufficient stock for product: " + product.getName());
        }

        item.setQuantity(updatedQty);
        return cartItemRepository.save(item);
    }

    public List<CartItem> getCart(String cartId) {
        return cartItemRepository.findByCartId(cartId);
    }

    // 4. Final checkout
    @Transactional
    public CheckoutResponse checkout(String cartId) {
        List<CartItem> items = cartItemRepository.findByCartId(cartId);
        if (items.isEmpty()) {
            throw new IllegalStateException("Cart is empty for: " + cartId);
        }

        Order order = new Order();
        order.setCartId(cartId);

        BigDecimal total = BigDecimal.ZERO;
        int totalUnits = 0;

        for (CartItem cartItem : items) {
            Product product = cartItem.getProduct();
            if (product.getStock() < cartItem.getQuantity()) {
                throw new IllegalStateException("Insufficient stock for: " + product.getName());
            }

            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setUnitPrice(product.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            order.getItems().add(orderItem);

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            totalUnits += cartItem.getQuantity();
        }

        order.setTotalAmount(total);
        Order savedOrder = orderRepository.save(order);
        cartItemRepository.deleteByCartId(cartId);

        return new CheckoutResponse(
                savedOrder.getId(),
                savedOrder.getCartId(),
                savedOrder.getTotalAmount(),
                totalUnits,
                savedOrder.getCreatedAt()
        );
    }

    public Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        try {
            productRepository.delete(product);
            productRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessRuleException("Cannot delete product " + id + " because it is referenced by cart items");
        }
    }

    @Transactional
    public void removeCartItem(String cartId, Long productId) {
        CartItem item = cartItemRepository.findByCartIdAndProductId(cartId, productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cart item not found for cartId=" + cartId + ", productId=" + productId));
        cartItemRepository.delete(item);
    }
}