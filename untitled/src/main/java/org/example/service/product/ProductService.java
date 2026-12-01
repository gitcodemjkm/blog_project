package org.example.service.product;

import java.util.List;
import org.example.entity.product.Product;
import org.example.repository.product.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> findAll() {
        return productRepository.findAll(Sort.by("id"));
    }

    public Product findOne(long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "상품을 찾을 수 없습니다."));
    }

    public Product create(String name, int priceWon, int stock) {
        return productRepository.save(new Product(name.strip(), priceWon, stock));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Product reserveStock(long id, int quantity) {
        Product product = productRepository.findForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "상품을 찾을 수 없습니다."));
        if (product.stock() < quantity) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "상품 재고가 부족합니다.");
        }
        product.decreaseStock(quantity);
        return product;
    }
}
