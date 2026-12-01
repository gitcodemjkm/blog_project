package org.example.entity.order;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.example.entity.member.Member;
import org.example.entity.product.Product;

@Entity
@Table(name = "orders")
public class PurchaseOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false)
    private Instant orderedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    @OrderBy("id ASC")
    private List<OrderLine> lines = new ArrayList<>();

    protected PurchaseOrder() {
    }

    public PurchaseOrder(Member member) {
        this.member = member;
        this.orderedAt = Instant.now();
    }

    public void addLine(Product product, int quantity) {
        lines.add(new OrderLine(this, product, quantity));
    }

    public Long getId() {
        return id;
    }

    public Instant getOrderedAt() {
        return orderedAt;
    }

    public List<OrderLine> getLines() {
        return List.copyOf(lines);
    }

    public long getTotalPriceWon() {
        return lines.stream()
                .mapToLong(line -> (long) line.getUnitPriceWon() * line.getQuantity())
                .sum();
    }
}
