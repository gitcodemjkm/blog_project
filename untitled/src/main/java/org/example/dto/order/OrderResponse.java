package org.example.dto.order;

import java.time.Instant;
import java.util.List;

public record OrderResponse(long id, Instant orderedAt, long totalPriceWon, List<Line> lines) {
    public record Line(long productId, String productName, int unitPriceWon, int quantity) {
    }
}
