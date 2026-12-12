package com.example.catalog.seo.history;

import com.example.catalog.category.Category;
import com.example.catalog.category.CategoryRepository;
import com.example.catalog.category.CategoryService;
import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SeoEntryEventService {

    private final SeoEntryEventRepository seoEntryEventRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public SeoEntryEventService(SeoEntryEventRepository seoEntryEventRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.seoEntryEventRepository = seoEntryEventRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public SeoEntryEventResponse create(SeoEntryEventRequest request) {
        return SeoEntryEventResponse.from(seoEntryEventRepository.save(new SeoEntryEvent(request.points(), request.label(), request.region(), request.locale())));
    }

    @Transactional(readOnly = true)
    public SeoEntryEventResponse get(long id) {
        return SeoEntryEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<SeoEntryEventResponse> list() {
        return seoEntryEventRepository.findAll().stream().map(SeoEntryEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return seoEntryEventRepository.findAll().stream()
                .collect(Collectors.groupingBy(SeoEntryEvent::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) seoEntryEventRepository.countByStatus("OPEN");
    }

    @Transactional
    public SeoEntryEventResponse recordEvent(String payload) {
        return SeoEntryEventResponse.from(seoEntryEventRepository.save(SeoEntryEvent.fromEvent(payload)));
    }

    @Transactional(readOnly = true)
    public SeoEntryEventBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new SeoEntryEventBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private SeoEntryEvent find(long id) {
        return seoEntryEventRepository.findById(id).orElseThrow(() -> new NotFoundException("SeoEntryEvent", id));
    }
}
