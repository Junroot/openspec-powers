package com.example.catalog.wishlist.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WishlistEventService {

    private final WishlistEventRepository wishlistEventRepository;

    public WishlistEventService(WishlistEventRepository wishlistEventRepository) {
        this.wishlistEventRepository = wishlistEventRepository;
    }

    @Transactional
    public WishlistEventResponse create(WishlistEventRequest request) {
        return WishlistEventResponse.from(wishlistEventRepository.save(new WishlistEvent(request.title(), request.channel(), request.reason())));
    }

    @Transactional(readOnly = true)
    public WishlistEventResponse get(long id) {
        return WishlistEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<WishlistEventResponse> list() {
        return wishlistEventRepository.findAll().stream().map(WishlistEventResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<WishlistEvent> old = wishlistEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        wishlistEventRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(157);
    }

    private WishlistEvent find(long id) {
        return wishlistEventRepository.findById(id).orElseThrow(() -> new NotFoundException("WishlistEvent", id));
    }
}
