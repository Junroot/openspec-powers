package com.example.catalog.waitlist.history;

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
public class WaitlistEventService {

    private final WaitlistEventRepository waitlistEventRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public WaitlistEventService(WaitlistEventRepository waitlistEventRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.waitlistEventRepository = waitlistEventRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public WaitlistEventResponse create(WaitlistEventRequest request) {
        return WaitlistEventResponse.from(waitlistEventRepository.save(new WaitlistEvent(request.quantity(), request.customerId(), request.locale(), request.reference())));
    }

    @Transactional(readOnly = true)
    public WaitlistEventResponse get(long id) {
        return WaitlistEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<WaitlistEventResponse> list() {
        return waitlistEventRepository.findAll().stream().map(WaitlistEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<WaitlistEventResponse> recent(int limit) {
        return waitlistEventRepository.findAll().stream()
                .sorted(Comparator.comparing(WaitlistEvent::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(WaitlistEventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(135));
        return (int) waitlistEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    @Transactional(readOnly = true)
    public WaitlistEventBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new WaitlistEventBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private WaitlistEvent find(long id) {
        return waitlistEventRepository.findById(id).orElseThrow(() -> new NotFoundException("WaitlistEvent", id));
    }
}
