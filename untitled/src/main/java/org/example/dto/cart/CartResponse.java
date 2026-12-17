package org.example.dto.cart;

import java.util.List;

public record CartResponse(long totalPriceWon, List<Item> items) {
    public record Item(long productId, String productName, int unitPriceWon, int quantity) {
    }
}
