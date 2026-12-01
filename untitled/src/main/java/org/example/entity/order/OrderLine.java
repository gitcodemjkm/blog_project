package org.example.entity.order;

import jakarta.persistence.*;
import org.example.entity.product.Product;

@Entity
@Table(name = "order_lines")
public class OrderLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private PurchaseOrder order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false, length = 150)
    private String productName;

    @Column(nullable = false)
    private int unitPriceWon;

    @Column(nullable = false)
    private int quantity;

    protected OrderLine() {
    }

    OrderLine(PurchaseOrder order, Product product, int quantity) {
        this.order = order;
        this.product = product;
        this.productName = product.name();
        this.unitPriceWon = product.priceWon();
        this.quantity = quantity;
    }

    public long getProductId() {
        return product.id();
    }

    public String getProductName() {
        return productName;
    }

    public int getUnitPriceWon() {
        return unitPriceWon;
    }

    public int getQuantity() {
        return quantity;
    }
}
