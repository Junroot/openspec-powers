package com.example.catalog.analytics.settings;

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
public class AnalyticsEventSettingService {

    private final AnalyticsEventSettingRepository analyticsEventSettingRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public AnalyticsEventSettingService(AnalyticsEventSettingRepository analyticsEventSettingRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.analyticsEventSettingRepository = analyticsEventSettingRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public AnalyticsEventSettingResponse create(AnalyticsEventSettingRequest request) {
        return AnalyticsEventSettingResponse.from(analyticsEventSettingRepository.save(new AnalyticsEventSetting(request.points(), request.region(), request.active())));
    }

    @Transactional(readOnly = true)
    public AnalyticsEventSettingResponse get(long id) {
        return AnalyticsEventSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<AnalyticsEventSettingResponse> list() {
        return analyticsEventSettingRepository.findAll().stream().map(AnalyticsEventSettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return analyticsEventSettingRepository.findAll().stream()
                .collect(Collectors.groupingBy(AnalyticsEventSetting::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) analyticsEventSettingRepository.countByStatus("OPEN");
    }

    @Transactional
    public AnalyticsEventSettingResponse recordEvent(String payload) {
        return AnalyticsEventSettingResponse.from(analyticsEventSettingRepository.save(AnalyticsEventSetting.fromEvent(payload)));
    }

    @Transactional(readOnly = true)
    public AnalyticsEventSettingBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new AnalyticsEventSettingBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private AnalyticsEventSetting find(long id) {
        return analyticsEventSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("AnalyticsEventSetting", id));
    }
}
