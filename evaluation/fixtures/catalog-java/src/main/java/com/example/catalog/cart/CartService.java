package com.example.catalog.cart;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartRepository cartRepository;

    public CartService(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    @Transactional
    public CartResponse create(CartRequest request) {
        return CartResponse.from(cartRepository.save(new Cart(request.title(), request.rating(), request.amountCents(), request.reference(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public CartResponse get(long id) {
        return CartResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<CartResponse> list() {
        return cartRepository.findAll().stream().map(CartResponse::from).toList();
    }

    @Transactional
    public CartResponse close(long id) {
        Cart value = find(id);
        value.close();
        return CartResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<CartResponse> byStatus(String status) {
        return cartRepository.findByStatus(status).stream().map(CartResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(165));
        int closed = 0;
        for (Cart value : cartRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private Cart find(long id) {
        return cartRepository.findById(id).orElseThrow(() -> new NotFoundException("Cart", id));
    }
}
