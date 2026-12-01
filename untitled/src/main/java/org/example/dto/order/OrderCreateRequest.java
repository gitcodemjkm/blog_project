package org.example.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

public record OrderCreateRequest(@NotEmpty @Size(max = 100) List<@NotNull @Valid Line> lines) {
    public record Line(@NotNull @Positive Long productId, @NotNull @Positive @Max(10000) Integer quantity) {
    }
}
