package org.example.controller.product;

import jakarta.validation.Valid;
import java.util.List;
import org.example.dto.product.ProductCreateRequest;
import org.example.dto.product.ProductResponse;
import org.example.entity.product.Product;
import org.example.service.product.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponse> listProducts() {
        return productService.findAll().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ProductResponse findOne(@PathVariable long id) {
        return toResponse(productService.findOne(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody ProductCreateRequest request) {
        return toResponse(productService.create(request.name(), request.priceWon(), request.stock()));
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(product.id(), product.name(), product.priceWon(), product.stock());
    }
}
