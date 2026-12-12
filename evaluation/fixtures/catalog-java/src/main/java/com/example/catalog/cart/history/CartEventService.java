package com.example.catalog.cart.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartEventService {

    private final CartEventRepository cartEventRepository;

    public CartEventService(CartEventRepository cartEventRepository) {
        this.cartEventRepository = cartEventRepository;
    }

    @Transactional
    public CartEventResponse create(CartEventRequest request) {
        return CartEventResponse.from(cartEventRepository.save(new CartEvent(request.quantity(), request.channel(), request.priority(), request.attempts())));
    }

    @Transactional(readOnly = true)
    public CartEventResponse get(long id) {
        return CartEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<CartEventResponse> list() {
        return cartEventRepository.findAll().stream().map(CartEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<CartEventResponse> recent(int limit) {
        return cartEventRepository.findAll().stream()
                .sorted(Comparator.comparing(CartEvent::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(CartEventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(100));
        return (int) cartEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private CartEvent find(long id) {
        return cartEventRepository.findById(id).orElseThrow(() -> new NotFoundException("CartEvent", id));
    }
}
