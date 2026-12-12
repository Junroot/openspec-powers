package com.example.catalog.subscription.history;

import com.example.catalog.category.Category;
import com.example.catalog.category.CategoryRepository;
import com.example.catalog.category.CategoryService;
import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubscriptionEventService {

    private final SubscriptionEventRepository subscriptionEventRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public SubscriptionEventService(SubscriptionEventRepository subscriptionEventRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.subscriptionEventRepository = subscriptionEventRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public SubscriptionEventResponse create(SubscriptionEventRequest request) {
        return SubscriptionEventResponse.from(subscriptionEventRepository.save(new SubscriptionEvent(request.points(), request.reason(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public SubscriptionEventResponse get(long id) {
        return SubscriptionEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<SubscriptionEventResponse> list() {
        return subscriptionEventRepository.findAll().stream().map(SubscriptionEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<SubscriptionEventResponse> recent(int limit) {
        return subscriptionEventRepository.findAll().stream()
                .sorted(Comparator.comparing(SubscriptionEvent::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(SubscriptionEventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(55));
        return (int) subscriptionEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    @Transactional(readOnly = true)
    public SubscriptionEventBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new SubscriptionEventBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private SubscriptionEvent find(long id) {
        return subscriptionEventRepository.findById(id).orElseThrow(() -> new NotFoundException("SubscriptionEvent", id));
    }
}
