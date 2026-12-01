package org.example.service.order;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.example.service.member.MemberService;
import org.example.entity.order.PurchaseOrder;
import org.example.repository.order.OrderRepository;
import org.example.entity.product.Product;
import org.example.service.product.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final MemberService members;
    private final ProductService products;

    public OrderService(OrderRepository orders, MemberService members, ProductService products) {
        this.orders = orders;
        this.members = members;
        this.products = products;
    }

    @Transactional
    public PurchaseOrder place(String email, List<Line> lines) {
        Map<Long, Integer> quantities = new TreeMap<>();
        for (Line line : lines) {
            if (quantities.putIfAbsent(line.productId(), line.quantity()) != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "같은 상품은 주문에 한 번만 넣어 주세요.");
            }
        }

        PurchaseOrder order = new PurchaseOrder(members.findByEmail(email));
        // 상품 ID 순서로 잠가 여러 주문이 같은 상품을 담을 때 잠금 순서를 맞춥니다.
        quantities.forEach((productId, quantity) -> {
            Product product = products.reserveStock(productId, quantity);
            order.addLine(product, quantity);
        });
        return orders.save(order);
    }

    public List<PurchaseOrder> findAll(String email) {
        return orders.findAllByMember_EmailOrderByIdDesc(email);
    }

    public PurchaseOrder findOne(String email, long id) {
        return orders.findByIdAndMember_Email(id, email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "주문을 찾을 수 없습니다."));
    }

    public record Line(long productId, int quantity) {
    }
}
