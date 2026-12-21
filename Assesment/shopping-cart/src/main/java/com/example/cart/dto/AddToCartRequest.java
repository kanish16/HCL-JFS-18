package com.example.cart.dto;

import jakarta.validation.constraints.*;

public record AddToCartRequest(
        @NotBlank String cartId,
        @NotNull Long productId,
        @NotNull @Min(1) Integer quantity
) {}