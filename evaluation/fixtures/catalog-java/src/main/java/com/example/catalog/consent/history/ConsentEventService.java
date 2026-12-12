package com.example.catalog.consent.history;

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
public class ConsentEventService {

    private final ConsentEventRepository consentEventRepository;
    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public ConsentEventService(ConsentEventRepository consentEventRepository, ItemRepository itemRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.consentEventRepository = consentEventRepository;
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public ConsentEventResponse create(ConsentEventRequest request) {
        return ConsentEventResponse.from(consentEventRepository.save(new ConsentEvent(request.title(), request.label(), request.source(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public ConsentEventResponse get(long id) {
        return ConsentEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ConsentEventResponse> list() {
        return consentEventRepository.findAll().stream().map(ConsentEventResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<ConsentEvent> old = consentEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        consentEventRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(52);
    }

    @Transactional(readOnly = true)
    public ConsentEventItemView itemView(long id) {
        ConsentEvent value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new ConsentEventItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public ConsentEventBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new ConsentEventBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private ConsentEvent find(long id) {
        return consentEventRepository.findById(id).orElseThrow(() -> new NotFoundException("ConsentEvent", id));
    }
}
