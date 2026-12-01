package org.example.controller.order;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.example.dto.order.OrderCreateRequest;
import org.example.dto.order.OrderResponse;
import org.example.entity.order.PurchaseOrder;
import org.example.service.order.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse place(Principal principal, @Valid @RequestBody OrderCreateRequest request) {
        List<OrderService.Line> lines = request.lines().stream()
                .map(line -> new OrderService.Line(line.productId(), line.quantity()))
                .toList();
        return toResponse(orders.place(principal.getName(), lines));
    }

    @GetMapping
    public List<OrderResponse> list(Principal principal) {
        return orders.findAll(principal.getName()).stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public OrderResponse findOne(Principal principal, @PathVariable long id) {
        return toResponse(orders.findOne(principal.getName(), id));
    }

    private OrderResponse toResponse(PurchaseOrder order) {
        List<OrderResponse.Line> lines = order.getLines().stream()
                .map(line -> new OrderResponse.Line(line.getProductId(), line.getProductName(),
                        line.getUnitPriceWon(), line.getQuantity()))
                .toList();
        long total = order.getTotalPriceWon();
        return new OrderResponse(order.getId(), order.getOrderedAt(), total, lines);
    }
}
