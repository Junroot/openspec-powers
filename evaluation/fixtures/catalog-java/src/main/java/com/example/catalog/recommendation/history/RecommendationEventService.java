package com.example.catalog.recommendation.history;

import com.example.catalog.category.Category;
import com.example.catalog.category.CategoryRepository;
import com.example.catalog.category.CategoryService;
import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecommendationEventService {

    private final RecommendationEventRepository recommendationEventRepository;
    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public RecommendationEventService(RecommendationEventRepository recommendationEventRepository, ItemRepository itemRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.recommendationEventRepository = recommendationEventRepository;
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public RecommendationEventResponse create(RecommendationEventRequest request) {
        return RecommendationEventResponse.from(recommendationEventRepository.save(new RecommendationEvent(request.label(), request.reason(), request.amountCents(), request.source(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public RecommendationEventResponse get(long id) {
        return RecommendationEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<RecommendationEventResponse> list() {
        return recommendationEventRepository.findAll().stream().map(RecommendationEventResponse::from).toList();
    }

    @Transactional
    public RecommendationEventResponse close(long id) {
        RecommendationEvent value = find(id);
        value.close();
        return RecommendationEventResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<RecommendationEventResponse> byStatus(String status) {
        return recommendationEventRepository.findByStatus(status).stream().map(RecommendationEventResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(161));
        int closed = 0;
        for (RecommendationEvent value : recommendationEventRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    @Transactional(readOnly = true)
    public RecommendationEventItemView itemView(long id) {
        RecommendationEvent value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new RecommendationEventItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public RecommendationEventBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new RecommendationEventBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private RecommendationEvent find(long id) {
        return recommendationEventRepository.findById(id).orElseThrow(() -> new NotFoundException("RecommendationEvent", id));
    }
}
