package org.example.repository.order;

import java.util.List;
import java.util.Optional;
import org.example.entity.order.PurchaseOrder;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<PurchaseOrder, Long> {
    @EntityGraph(attributePaths = {"lines", "lines.product"})
    List<PurchaseOrder> findAllByMember_EmailOrderByIdDesc(String email);

    @EntityGraph(attributePaths = {"lines", "lines.product"})
    Optional<PurchaseOrder> findByIdAndMember_Email(long id, String email);
}
