package org.example.dto.cart;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CartQuantityRequest(@NotNull @Positive @Max(10000) Integer quantity) {
}
