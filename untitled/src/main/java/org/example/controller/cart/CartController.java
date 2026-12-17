package org.example.controller.cart;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.example.dto.cart.CartAddRequest;
import org.example.dto.cart.CartQuantityRequest;
import org.example.dto.cart.CartResponse;
import org.example.entity.product.Product;
import org.example.service.cart.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cart;

    public CartController(CartService cart) {
        this.cart = cart;
    }

    @GetMapping
    public CartResponse list(Principal principal) {
        List<CartResponse.Item> items = cart.list(principal.getName()).stream().map(item -> {
            Product product = item.getProduct();
            return new CartResponse.Item(product.id(), product.name(), product.priceWon(), item.getQuantity());
        }).toList();
        long total = items.stream().mapToLong(item -> (long) item.unitPriceWon() * item.quantity()).sum();
        return new CartResponse(total, items);
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void add(Principal principal, @Valid @RequestBody CartAddRequest request) {
        cart.add(principal.getName(), request.productId(), request.quantity());
    }

    @PatchMapping("/items/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeQuantity(Principal principal, @PathVariable("productId") long productId,
                               @Valid @RequestBody CartQuantityRequest request) {
        cart.changeQuantity(principal.getName(), productId, request.quantity());
    }

    @DeleteMapping("/items/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(Principal principal, @PathVariable("productId") long productId) {
        cart.remove(principal.getName(), productId);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clear(Principal principal) {
        cart.clear(principal.getName());
    }
}
