package com.example.catalog.recommendation;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecommendationService {

    private final RecommendationRepository recommendationRepository;
    private final ItemRepository itemRepository;

    public RecommendationService(RecommendationRepository recommendationRepository, ItemRepository itemRepository) {
        this.recommendationRepository = recommendationRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public RecommendationResponse create(RecommendationRequest request) {
        return RecommendationResponse.from(recommendationRepository.save(new Recommendation(request.rating(), request.channel(), request.region(), request.amountCents(), request.customerId(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public RecommendationResponse get(long id) {
        return RecommendationResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<RecommendationResponse> list() {
        return recommendationRepository.findAll().stream().map(RecommendationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<RecommendationResponse> recent(int limit) {
        return recommendationRepository.findAll().stream()
                .sorted(Comparator.comparing(Recommendation::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(RecommendationResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(17));
        return (int) recommendationRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    @Transactional(readOnly = true)
    public RecommendationItemView itemView(long id) {
        Recommendation value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new RecommendationItemView(id, value.getItemId(), itemName);
    }

    private Recommendation find(long id) {
        return recommendationRepository.findById(id).orElseThrow(() -> new NotFoundException("Recommendation", id));
    }
}
