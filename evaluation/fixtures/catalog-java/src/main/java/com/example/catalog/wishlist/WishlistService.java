package com.example.catalog.wishlist;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;

    public WishlistService(WishlistRepository wishlistRepository) {
        this.wishlistRepository = wishlistRepository;
    }

    @Transactional
    public WishlistResponse create(WishlistRequest request) {
        return WishlistResponse.from(wishlistRepository.save(new Wishlist(request.channel(), request.priority(), request.customerId(), request.locale())));
    }

    @Transactional(readOnly = true)
    public WishlistResponse get(long id) {
        return WishlistResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<WishlistResponse> list() {
        return wishlistRepository.findAll().stream().map(WishlistResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return wishlistRepository.findAll().stream()
                .collect(Collectors.groupingBy(Wishlist::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) wishlistRepository.countByStatus("OPEN");
    }

    @Transactional
    public WishlistResponse recordEvent(String payload) {
        return WishlistResponse.from(wishlistRepository.save(Wishlist.fromEvent(payload)));
    }

    private Wishlist find(long id) {
        return wishlistRepository.findById(id).orElseThrow(() -> new NotFoundException("Wishlist", id));
    }
}
