package com.example.catalog.featureflag;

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
public class FeatureFlagService {

    private final FeatureFlagRepository featureFlagRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public FeatureFlagService(FeatureFlagRepository featureFlagRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.featureFlagRepository = featureFlagRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public FeatureFlagResponse create(FeatureFlagRequest request) {
        return FeatureFlagResponse.from(featureFlagRepository.save(new FeatureFlag(request.title(), request.points(), request.priority(), request.attempts())));
    }

    @Transactional(readOnly = true)
    public FeatureFlagResponse get(long id) {
        return FeatureFlagResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<FeatureFlagResponse> list() {
        return featureFlagRepository.findAll().stream().map(FeatureFlagResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<FeatureFlag> old = featureFlagRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        featureFlagRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(62);
    }

    @Transactional(readOnly = true)
    public FeatureFlagBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new FeatureFlagBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private FeatureFlag find(long id) {
        return featureFlagRepository.findById(id).orElseThrow(() -> new NotFoundException("FeatureFlag", id));
    }
}
