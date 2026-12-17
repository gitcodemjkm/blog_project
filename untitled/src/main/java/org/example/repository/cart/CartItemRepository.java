package org.example.repository.cart;

import java.util.List;
import java.util.Optional;
import org.example.entity.cart.CartItem;
import org.example.entity.member.Member;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    @EntityGraph(attributePaths = "product")
    List<CartItem> findAllByMember_EmailOrderByIdAsc(String email);

    Optional<CartItem> findByMemberAndProduct_Id(Member member, long productId);

    long countByMember(Member member);

    void deleteAllByMember(Member member);

    @Query("select c.product.id as productId, c.quantity as quantity from CartItem c where c.member = ?1")
    List<CheckoutItem> findForCheckout(Member member);

    interface CheckoutItem {
        long getProductId();
        int getQuantity();
    }
}
