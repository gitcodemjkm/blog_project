package org.example.dto.cart;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CartAddRequest(@NotNull @Positive Long productId,
                             @NotNull @Positive @Max(10000) Integer quantity) {
}
