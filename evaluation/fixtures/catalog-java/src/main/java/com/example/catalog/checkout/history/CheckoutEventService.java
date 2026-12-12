package com.example.catalog.checkout.history;

import com.example.catalog.category.Category;
import com.example.catalog.category.CategoryRepository;
import com.example.catalog.category.CategoryService;
import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckoutEventService {

    private final CheckoutEventRepository checkoutEventRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public CheckoutEventService(CheckoutEventRepository checkoutEventRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.checkoutEventRepository = checkoutEventRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public CheckoutEventResponse create(CheckoutEventRequest request) {
        return CheckoutEventResponse.from(checkoutEventRepository.save(new CheckoutEvent(request.title(), request.rating(), request.points(), request.priority(), request.reference())));
    }

    @Transactional(readOnly = true)
    public CheckoutEventResponse get(long id) {
        return CheckoutEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<CheckoutEventResponse> list() {
        return checkoutEventRepository.findAll().stream().map(CheckoutEventResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<CheckoutEvent> old = checkoutEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        checkoutEventRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(30);
    }

    @Transactional(readOnly = true)
    public CheckoutEventBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new CheckoutEventBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private CheckoutEvent find(long id) {
        return checkoutEventRepository.findById(id).orElseThrow(() -> new NotFoundException("CheckoutEvent", id));
    }
}
