package org.example.service.cart;

import java.util.List;
import org.example.entity.cart.CartItem;
import org.example.entity.member.Member;
import org.example.entity.order.PurchaseOrder;
import org.example.entity.product.Product;
import org.example.repository.cart.CartItemRepository;
import org.example.repository.member.MemberRepository;
import org.example.service.order.OrderService;
import org.example.service.product.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class CartService {
    private final CartItemRepository items;
    private final MemberRepository members;
    private final ProductService products;
    private final OrderService orders;

    public CartService(CartItemRepository items, MemberRepository members, ProductService products, OrderService orders) {
        this.items = items;
        this.members = members;
        this.products = products;
        this.orders = orders;
    }

    @Transactional(readOnly = true)
    public List<CartItem> list(String email) {
        return items.findAllByMember_EmailOrderByIdAsc(email);
    }

    public void add(String email, long productId, int quantity) {
        Member member = lockMember(email);
        Product product = products.findOne(productId);
        CartItem item = items.findByMemberAndProduct_Id(member, productId).orElse(null);
        int total = quantity + (item == null ? 0 : item.getQuantity());
        checkQuantity(product, total);
        if (item != null) {
            item.changeQuantity(total);
            return;
        }
        if (items.countByMember(member) >= 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "상품은 최대 100종까지 담을 수 있습니다.");
        }
        items.save(new CartItem(member, product, quantity));
    }

    public void changeQuantity(String email, long productId, int quantity) {
        CartItem item = findItem(lockMember(email), productId);
        checkQuantity(item.getProduct(), quantity);
        item.changeQuantity(quantity);
    }

    public void remove(String email, long productId) {
        items.delete(findItem(lockMember(email), productId));
    }

    public void clear(String email) {
        items.deleteAllByMember(lockMember(email));
    }

    public PurchaseOrder checkout(String email) {
        Member member = lockMember(email);
        // 상품은 주문 서비스에서 재고 잠금을 얻을 때 처음 조회합니다.
        List<OrderService.Line> lines = items.findForCheckout(member).stream()
                .map(item -> new OrderService.Line(item.getProductId(), item.getQuantity()))
                .toList();
        if (lines.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "장바구니가 비어 있습니다.");
        }
        PurchaseOrder order = orders.place(email, lines);
        items.deleteAllByMember(member);
        return order;
    }

    // 빈 장바구니에도 적용되도록 회원 행을 잠가 같은 회원의 변경과 주문을 순차 처리합니다.
    private Member lockMember(String email) {
        return members.findForUpdateByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private CartItem findItem(Member member, long productId) {
        return items.findByMemberAndProduct_Id(member, productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "장바구니에 없는 상품입니다."));
    }

    private void checkQuantity(Product product, int quantity) {
        if (quantity > 10000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "상품별 최대 수량은 10000개입니다.");
        }
        if (quantity > product.stock()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "상품 재고가 부족합니다.");
        }
    }
}
