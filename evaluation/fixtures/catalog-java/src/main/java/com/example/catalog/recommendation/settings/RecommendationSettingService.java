package com.example.catalog.recommendation.settings;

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
public class RecommendationSettingService {

    private final RecommendationSettingRepository recommendationSettingRepository;
    private final ItemRepository itemRepository;

    public RecommendationSettingService(RecommendationSettingRepository recommendationSettingRepository, ItemRepository itemRepository) {
        this.recommendationSettingRepository = recommendationSettingRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public RecommendationSettingResponse create(RecommendationSettingRequest request) {
        return RecommendationSettingResponse.from(recommendationSettingRepository.save(new RecommendationSetting(request.rating(), request.quantity(), request.region(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public RecommendationSettingResponse get(long id) {
        return RecommendationSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<RecommendationSettingResponse> list() {
        return recommendationSettingRepository.findAll().stream().map(RecommendationSettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<RecommendationSettingResponse> recent(int limit) {
        return recommendationSettingRepository.findAll().stream()
                .sorted(Comparator.comparing(RecommendationSetting::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(RecommendationSettingResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(39));
        return (int) recommendationSettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    @Transactional(readOnly = true)
    public RecommendationSettingItemView itemView(long id) {
        RecommendationSetting value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new RecommendationSettingItemView(id, value.getItemId(), itemName);
    }

    private RecommendationSetting find(long id) {
        return recommendationSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("RecommendationSetting", id));
    }
}
